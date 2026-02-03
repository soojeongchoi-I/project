# 모델관리 프로그램 구현 내역

> **작성일**: 2026-01-29
> **메뉴ID**: M0401
> **경로**: /models
> **아이콘**: fa-cubes

---

## 1. 개요

신용평가 모델의 등록, 학습, 배포를 관리하는 프로그램입니다.

### 1.1 주요 기능
- 모델 목록 조회 (검색, 필터, 페이지네이션)
- 모델 상세 조회 (성능 지표, 변수 중요도, 변경 이력)
- 모델 등록 (알고리즘별 하이퍼파라미터 설정)
- 모델 학습 실행 (Django AI Engine 연동)
- 학습 상태 조회 (진행률 폴링)
- 운영 모델 배포

### 1.2 모델 상태 흐름
```
DRAFT → TRAINING → READY → DEPLOYED → ARCHIVED
                     ↓
                   FAILED
```

---

## 2. API 목록

| API ID | Method | Endpoint | 설명 | 권한 |
|--------|--------|----------|------|------|
| API-MODEL-LIST | GET | /api/v1/models | 모델 목록 조회 | USER, ANALYST, ADMIN |
| API-MODEL-RGST | POST | /api/v1/models | 모델 등록 | ANALYST, ADMIN |
| API-MODEL-GET | GET | /api/v1/models/{modelId} | 모델 상세 조회 | USER, ANALYST, ADMIN |
| API-MODEL-TRAIN | POST | /api/v1/models/train | 모델 학습 실행 | ANALYST, ADMIN |
| API-MODEL-TRAIN-STAT | GET | /api/v1/models/train/{modelId} | 학습 상태 조회 | USER, ANALYST, ADMIN |
| API-MODEL-DEPLOY | PUT | /api/v1/models/{modelId}/deploy | 운영 배포 | ADMIN |

---

## 3. Database 변경 사항

### 3.1 신규 파일

#### database/sp_model.sql
DDL 및 Stored Procedure 정의

**테이블 (3개)**
| 테이블명 | 설명 |
|---------|------|
| TB_CREDIT_MODEL | 신용평가 모델 정보 (23개 컬럼) |
| TB_MODEL_VARIABLE | 모델별 사용 변수 (11개 컬럼) |
| TB_MODEL_CHANGE_HIST | 모델 변경 이력 (9개 컬럼) |

**시퀀스 (2개)**
- SEQ_MODEL_VARIABLE
- SEQ_MODEL_CHANGE_HIST

**인덱스 (5개)**
- IDX_CREDIT_MODEL_COMPANY
- IDX_CREDIT_MODEL_STATUS
- IDX_CREDIT_MODEL_ALGO
- IDX_MODEL_VARIABLE_MODEL
- IDX_MODEL_CHANGE_MODEL

**Stored Procedures (7개)**
| SP명 | 설명 |
|------|------|
| SP_SELECT_MODEL_LIST | 모델 목록 조회 (SYS_REFCURSOR) |
| SP_SELECT_MODEL_DETAIL | 모델 상세 조회 (3개 CURSOR) |
| SP_INSERT_MODEL | 모델 등록 |
| SP_UPDATE_MODEL_STATUS | 상태 변경 + 이력 등록 |
| SP_UPDATE_MODEL_METRICS | 성능 지표 업데이트 |
| SP_UPDATE_MODEL_PROGRESS | 학습 진행률 업데이트 |
| SP_INSERT_MODEL_VARIABLES | 변수 일괄 등록 |

#### database/model_code_data.sql
종합코드 초기 데이터

| 대분류코드 | 소분류코드 | 코드명 |
|-----------|-----------|--------|
| CHANGE_TYPE | TRAIN_START | 학습시작 |
| CHANGE_TYPE | TRAIN_COMPLETE | 학습완료 |
| CHANGE_TYPE | TRAIN_FAIL | 학습실패 |
| CHANGE_TYPE | DEPLOY | 배포 |
| CHANGE_TYPE | ARCHIVE | 보관 |
| VARIABLE_TYPE | NUMERIC | 수치형 |
| VARIABLE_TYPE | CATEGORICAL | 범주형 |
| APPROVAL_STATUS | DRAFT | 초안 |
| APPROVAL_STATUS | TRAINING | 학습중 |
| APPROVAL_STATUS | READY | 배포대기 |
| APPROVAL_STATUS | DEPLOYED | 운영중 |
| APPROVAL_STATUS | ARCHIVED | 보관 |
| APPROVAL_STATUS | FAILED | 실패 |

#### database/model_message_data.sql
메시지코드 초기 데이터 (18개)

| 코드 | 유형 | 메시지 |
|------|------|--------|
| MSG_MDL_I001 | INFO | 모델이 등록되었습니다. |
| MSG_MDL_I002 | INFO | 모델 학습이 시작되었습니다. |
| MSG_MDL_I003 | INFO | 모델 학습이 완료되었습니다. |
| MSG_MDL_I004 | INFO | 모델이 운영 환경에 배포되었습니다. |
| MSG_MDL_I005 | INFO | 모델이 보관 처리되었습니다. |
| MSG_MDL_I006 | INFO | 모델 정보가 조회되었습니다. |
| MSG_MDL_W001 | WARNING | 학습 중인 모델이 있습니다. |
| MSG_MDL_W002 | WARNING | 이미 배포된 모델이 있습니다. |
| MSG_MDL_W003 | WARNING | 학습 데이터가 부족합니다. |
| MSG_MDL_E001 | ERROR | 모델을 찾을 수 없습니다. |
| MSG_MDL_E002 | ERROR | 동일한 모델명이 이미 존재합니다. |
| MSG_MDL_E003 | ERROR | 모델 등록에 실패했습니다. |
| MSG_MDL_E004 | ERROR | 모델 학습에 실패했습니다. |
| MSG_MDL_E005 | ERROR | 모델 배포에 실패했습니다. |
| MSG_MDL_E006 | ERROR | 현재 상태에서 수행할 수 없는 작업입니다. |
| MSG_MDL_E007 | ERROR | 유효하지 않은 알고리즘 유형입니다. |
| MSG_MDL_E008 | ERROR | 학습 상태 조회에 실패했습니다. |
| MSG_MDL_E009 | ERROR | 학습 중인 모델이 있습니다. |

---

## 4. Backend 변경 사항

### 4.1 신규 파일

#### Controller
```
src/main/java/com/lgsh/credit/model/controller/ModelController.java
```
- 6개 REST API 엔드포인트
- @PreAuthorize 권한 체크
- CustomUserDetails에서 companyId, userId 추출

#### Service
```
src/main/java/com/lgsh/credit/model/service/ModelService.java
```
- SP 호출 패턴 (Map 기반 IN/OUT 파라미터)
- Oracle NUMBER → BigDecimal 캐스팅
- JSON 파싱 (ObjectMapper)

#### Mapper
```
src/main/java/com/lgsh/credit/model/mapper/ModelMapper.java
src/main/resources/mapper/model/ModelMapper.xml
```
- statementType="CALLABLE"
- SYS_REFCURSOR 결과 매핑

#### VO (3개)
```
src/main/java/com/lgsh/credit/model/vo/CreditModelVO.java
src/main/java/com/lgsh/credit/model/vo/ModelVariableVO.java
src/main/java/com/lgsh/credit/model/vo/ModelChangeHistVO.java
```

#### DTO (7개)
```
src/main/java/com/lgsh/credit/model/dto/ModelSearchRequest.java
src/main/java/com/lgsh/credit/model/dto/ModelCreateRequest.java
src/main/java/com/lgsh/credit/model/dto/ModelTrainRequest.java
src/main/java/com/lgsh/credit/model/dto/ModelDeployRequest.java
src/main/java/com/lgsh/credit/model/dto/ModelListResponse.java
src/main/java/com/lgsh/credit/model/dto/ModelDetailResponse.java
src/main/java/com/lgsh/credit/model/dto/ModelTrainStatusResponse.java
```

### 4.2 수정 파일

#### ErrorCode.java
```
src/main/java/com/lgsh/global/common/exception/ErrorCode.java
```
추가된 에러코드:
| 코드 | HTTP 상태 | 설명 |
|------|----------|------|
| MODEL_NOT_FOUND | 404 | 모델을 찾을 수 없습니다 |
| DUPLICATE_MODEL_NAME | 409 | 동일한 모델명이 이미 존재합니다 |
| MODEL_CREATE_FAILED | 500 | 모델 등록에 실패했습니다 |
| MODEL_TRAIN_FAILED | 500 | 모델 학습에 실패했습니다 |
| MODEL_DEPLOY_FAILED | 500 | 모델 배포에 실패했습니다 |
| INVALID_MODEL_STATUS | 400 | 현재 상태에서 수행할 수 없는 작업입니다 |
| INVALID_ALGORITHM_TYPE | 400 | 유효하지 않은 알고리즘 유형입니다 |
| MODEL_TRAINING_IN_PROGRESS | 409 | 학습 중인 모델이 있습니다 |

---

## 5. Frontend 변경 사항

### 5.1 신규 파일

#### 페이지
```
src/pages/model/ModelListPage.tsx
src/pages/model/ModelListPage.css
src/pages/model/index.ts
```

**주요 기능**:
- ResizableTitle 컴포넌트 (컬럼 리사이징)
- localStorage 저장 (컬럼 너비/표시 설정)
- Popover + Checkbox (컬럼 표시 토글)
- 검색 폼 (알고리즘, 모델유형, 승인상태, 키워드)
- 테이블 (정렬, 페이지네이션)
- 모델 등록 모달 (Tabs + 알고리즘별 하이퍼파라미터)
- 모델 상세 모달 (성능 지표, 변경 이력)
- 학습 진행 모달 (Progress, Timeline, 5초 폴링)

#### API 서비스
```
src/services/modelService.ts
```

#### 타입 정의
```
src/types/model.ts
```
주요 타입:
- CreditModel, ModelMetrics, ConfusionMatrix, RocCurvePoint
- FeatureImportance, ModelChangeHist
- ModelSearchParams, ModelCreateRequest, ModelTrainRequest
- ModelListResponse, ModelDetailResponse, ModelTrainStatusResponse
- AlgorithmType, ModelType, ApprovalStatus

### 5.2 수정 파일

#### src/types/index.ts
```typescript
export * from './model';
```

#### src/routes/index.tsx
```typescript
const ModelListPage = lazy(() => import('@/pages/model/ModelListPage'));

// routes 배열에 추가
{
  path: 'models',
  element: ModelListPage,
  title: '모델관리',
  menuId: 'M0401',
},
```

---

## 6. 파일 목록 요약

### 6.1 신규 파일 (20개)

| 구분 | 파일 경로 |
|------|----------|
| DB | database/sp_model.sql |
| DB | database/model_code_data.sql |
| DB | database/model_message_data.sql |
| BE | src/main/java/com/lgsh/credit/model/controller/ModelController.java |
| BE | src/main/java/com/lgsh/credit/model/service/ModelService.java |
| BE | src/main/java/com/lgsh/credit/model/mapper/ModelMapper.java |
| BE | src/main/resources/mapper/model/ModelMapper.xml |
| BE | src/main/java/com/lgsh/credit/model/vo/CreditModelVO.java |
| BE | src/main/java/com/lgsh/credit/model/vo/ModelVariableVO.java |
| BE | src/main/java/com/lgsh/credit/model/vo/ModelChangeHistVO.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelSearchRequest.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelCreateRequest.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelTrainRequest.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelDeployRequest.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelListResponse.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelDetailResponse.java |
| BE | src/main/java/com/lgsh/credit/model/dto/ModelTrainStatusResponse.java |
| FE | src/pages/model/ModelListPage.tsx |
| FE | src/pages/model/ModelListPage.css |
| FE | src/pages/model/index.ts |
| FE | src/services/modelService.ts |
| FE | src/types/model.ts |

### 6.2 수정 파일 (3개)

| 구분 | 파일 경로 | 변경 내용 |
|------|----------|----------|
| BE | src/main/java/com/lgsh/global/common/exception/ErrorCode.java | 모델 에러코드 8개 추가 |
| FE | src/types/index.ts | model 타입 export 추가 |
| FE | src/routes/index.tsx | /models 라우트 등록 |

---

## 7. 빌드 검증

### 7.1 Backend
```bash
cd c:\DEV_LGSH\lgsh-backend-api\lgsh_merged_v2
.\gradlew.bat build -x test
# BUILD SUCCESSFUL
```

### 7.2 Frontend
```bash
cd c:\DEV_LGSH\lgsh-frontend\lgsh_front_merged_v2
npm run build
# 모델관리 관련 에러 없음 (기존 파일의 pre-existing 에러만 존재)
```

---

## 8. 테스트 방법

### 8.1 API 테스트 (curl)

```bash
# 1. 로그인 후 토큰 획득
TOKEN="Bearer eyJ..."

# 2. 모델 목록 조회
curl -X GET "http://localhost:8080/api/v1/models?page=1&size=20" \
  -H "Authorization: $TOKEN"

# 3. 모델 등록
curl -X POST "http://localhost:8080/api/v1/models" \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "modelNm": "XGBoost 모델 v1",
    "modelType": "MAIN",
    "algorithmType": "XGBOOST",
    "modelDesc": "테스트 모델",
    "hyperParameters": {
      "maxDepth": 6,
      "learningRate": 0.1,
      "nEstimators": 100
    }
  }'

# 4. 모델 상세 조회
curl -X GET "http://localhost:8080/api/v1/models/{modelId}" \
  -H "Authorization: $TOKEN"

# 5. 모델 학습 실행
curl -X POST "http://localhost:8080/api/v1/models/train" \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "modelId": "{modelId}",
    "trainingConfig": {
      "testSize": 0.2,
      "randomState": 42,
      "crossValidation": 5
    }
  }'

# 6. 학습 상태 조회
curl -X GET "http://localhost:8080/api/v1/models/train/{modelId}" \
  -H "Authorization: $TOKEN"

# 7. 모델 배포
curl -X PUT "http://localhost:8080/api/v1/models/{modelId}/deploy" \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "deployReason": "운영 배포"
  }'
```

---

## 9. 참고 사항

### 9.1 Django AI Engine 연동
모델 학습 실행 시 Django AI Engine API 호출이 필요합니다.
- URL: `http://django-server:8000/api/v1/ml/train`
- 현재 코드는 주석 처리되어 있으며, 실제 연동 시 주석 해제 필요

### 9.2 알고리즘별 하이퍼파라미터

| 알고리즘 | 파라미터 |
|---------|---------|
| LOGISTIC | C, maxIter, solver |
| XGBOOST | maxDepth, learningRate, nEstimators, minChildWeight, subsample, colsampleBytree |
| TABNET | nSteps, nD, nA, gamma, nIndependent, nShared |

---

## 10. 기존 테이블 구조 맞춤 수정 (2026-01-29)

기존 데이터베이스에 이미 생성된 테이블 구조에 맞게 코드를 수정했습니다.

### 10.1 수정된 파일

| 구분 | 파일 | 변경 내용 |
|------|------|----------|
| BE | CreditModelVO.java | 기존 테이블 컬럼에 맞게 필드 정리 (accuracy, precision, recall 등 제거) |
| BE | ModelVariableVO.java | encodingType, weight 필드 추가, 불필요 필드 제거 |
| BE | ModelDetailResponse.java | metrics 내부 클래스 제거, 직접 필드로 변경 |
| BE | ModelListResponse.java | accuracy 필드 제거 |
| BE | ModelCreateRequest.java | modelDesc 필드 제거 |
| BE | ModelService.java | 간소화된 VO/DTO 구조에 맞게 수정 |
| BE | ModelMapper.xml | ResultMap 및 SP 호출 파라미터 수정 |
| DB | sp_model.sql | DDL 제거, SP만 유지 (기존 테이블 사용) |
| FE | model.ts | ModelVariable 타입 추가, 불필요 타입 제거 |
| FE | ModelListPage.tsx | APPROVED 상태 추가, metrics 참조 방식 변경 |

### 10.2 기존 테이블 구조

**TB_CREDIT_MODEL 주요 컬럼:**
- MODEL_ID, COMPANY_ID, MODEL_NM, MODEL_TYPE, MODEL_VERSION
- ALGORITHM_TYPE, MODEL_FILE_PATH
- TRAINING_DATA_CNT, AUC_SCORE, KS_STAT, GINI_COEF
- EVAL_REPORT_JSON, FEATURE_LIST_JSON
- APPROVAL_STATUS (DRAFT/APPROVED/DEPLOYED)
- APPROVED_DT, DEPLOYED_DT, RETIRED_DT

**TB_MODEL_VARIABLE 주요 컬럼:**
- VARIABLE_SEQ, MODEL_ID, VARIABLE_NM
- VARIABLE_TYPE (NUMERIC/CATEGORICAL)
- ENCODING_TYPE (WOE/ONE-HOT/EMBEDDING)
- VARIABLE_ORDER, WEIGHT

---

*문서 버전: 1.1*
