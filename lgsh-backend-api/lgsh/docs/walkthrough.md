# Backend Menu 기능 통합 완료

backend 폴더의 Menu 관리 기능을 lgsh 프로젝트에 성공적으로 통합했습니다.

## 작업 요약

backend 폴더에 있던 메뉴 관리 기능(Controller, Service, Mapper, DTO)을 lgsh 프로젝트의 구조에 맞게 통합했습니다. 기존 프로젝트의 `com.lgsh.credit` 패키지 구조와 `ApiResponse`, `ErrorCode` 사용 방식을 따르도록 코드를 조정했습니다.

## 생성된 파일

### 1. Menu Domain Package (`com.lgsh.credit.menu`)

#### [MenuDTO.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/dto/MenuDTO.java)

메뉴 데이터 전송 객체를 정의합니다:
- `MenuItem`: 메뉴 항목 (계층 구조 지원)
- `MenuPermission`: 메뉴별 권한 정보
- `UserMenuResponse`: 사용자 메뉴 조회 응답
- `MenuTreeResponse`: 전체 메뉴 트리 응답
- `MenuRequest`: 메뉴 등록/수정 요청

---

#### [MenuMapper.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/mapper/MenuMapper.java)

MyBatis 인터페이스로 다음 기능을 제공합니다:
- `selectMenusByRole`: 역할별 메뉴 조회
- `selectMenuPermissionsByRole`: 역할별 메뉴 권한 조회
- `selectAllMenus`: 전체 메뉴 조회
- `selectMenuById`: 메뉴 상세 조회
- `insertMenu`: 메뉴 등록
- `updateMenu`: 메뉴 수정
- `deleteMenu`: 메뉴 삭제 (논리적 삭제)
- `countChildMenus`: 하위 메뉴 개수 조회

---

#### [MenuMapper.xml](file:///c:/workspace/Project_spring/lgsh/src/main/resources/mapper/menu/MenuMapper.xml)

MyBatis SQL 매퍼 파일로 Oracle DB 쿼리를 정의합니다:
- `TB_SYS_MENU` 테이블: 메뉴 정보
- `TB_SYS_ROLE_MENU` 테이블: 역할-메뉴 매핑 및 권한 정보
- CASE 문을 사용하여 'Y'/'N' 값을 Boolean으로 변환
- NVL 함수로 기본값 처리

---

#### [MenuService.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/service/MenuService.java)

비즈니스 로직을 처리합니다:
- `getUserMenus`: 사용자 역할에 따른 메뉴 트리 생성
- `getAllMenuTree`: 전체 메뉴 트리 조회 (관리자용)
- `getMenuById`: 메뉴 상세 조회
- `createMenu`: 메뉴 등록
- `updateMenu`: 메뉴 수정
- `deleteMenu`: 메뉴 삭제 (하위 메뉴 존재 시 예외 발생)
- `buildMenuTree`: 평면 메뉴 리스트를 계층 구조로 변환
- `sortMenus`: 정렬 순서에 따라 메뉴 정렬

---

#### [MenuController.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/controller/MenuController.java)

REST API 엔드포인트를 제공합니다:

**사용자용 API:**
- `GET /api/v1/menus/user`: 로그인한 사용자의 메뉴 조회

**관리자용 API:**
- `GET /api/v1/admin/menus/tree`: 전체 메뉴 트리 조회
- `GET /api/v1/admin/menus/{menuId}`: 메뉴 상세 조회
- `POST /api/v1/admin/menus`: 메뉴 등록
- `PUT /api/v1/admin/menus/{menuId}`: 메뉴 수정
- `DELETE /api/v1/admin/menus/{menuId}`: 메뉴 삭제

### 2. Global 컴포넌트 수정

#### [ErrorCode.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/global/common/exception/ErrorCode.java#L34-L38)

메뉴 관련 에러 코드 추가:
```java
// --- 메뉴 (MENU) ---
MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_MENU_001", "메뉴를 찾을 수 없습니다."),
DUPLICATE_MENU_ID(HttpStatus.CONFLICT, "ERR_MENU_002", "이미 존재하는 메뉴 ID입니다."),
MENU_HAS_CHILDREN(HttpStatus.BAD_REQUEST, "ERR_MENU_003", "하위 메뉴가 존재하여 삭제할 수 없습니다."),
NO_ROLE_INFO(HttpStatus.BAD_REQUEST, "ERR_MENU_004", "권한 정보가 없습니다.");
```

---

#### [ApiResponse.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/global/common/response/ApiResponse.java#L33-L36)

편의 메서드 추가:
```java
// 성공 응답 (데이터만 - 기본 메시지 사용)
public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<>(true, "SUCCESS", "성공", data);
}
```

## 주요 변경 사항

### 1. 패키지 구조 통일

backend의 `com.lgsh` 패키지를 lgsh 프로젝트의 `com.lgsh.credit.menu` 패키지로 변경하여 기존 구조와 일관성을 유지했습니다.

### 2. ApiResponse 형식 조정

backend 코드:
```java
// backend 원본
ApiResponse.success(response)
ApiResponse.error("A004", "권한 정보가 없습니다.")
```

lgsh 형식으로 변경:
```java
// lgsh 적용
ApiResponse.success(response)  // 새로 추가된 편의 메서드 사용
ErrorCode error = ErrorCode.NO_ROLE_INFO;
ApiResponse.error(error.getCode(), error.getMessage())  // ErrorCode enum 활용
```

### 3. 에러 처리 개선

하드코딩된 에러 코드와 메시지를 `ErrorCode` enum을 사용하도록 변경하여:
- 에러 코드 중앙 관리
- 타입 안정성 향상
- 일관된 HTTP 상태 코드 매핑

## 검증 결과

### ✅ 빌드 성공

```
> Task :compileJava
> Task :processResources
> Task :classes
> Task :resolveMainClassName
> Task :bootJar
> Task :jar
> Task :assemble
> Task :check
> Task :build

BUILD SUCCESSFUL in 11s
5 actionable tasks: 5 executed
```

모든 파일이 성공적으로 컴파일되었으며 에러가 없습니다.

### ✅ 파일 구조

```
com.lgsh.credit.menu/
├── controller/
│   └── MenuController.java
├── dto/
│   └── MenuDTO.java
├── mapper/
│   └── MenuMapper.java
└── service/
    └── MenuService.java

resources/mapper/
├── menu/
│   └── MenuMapper.xml
└── user/
    └── UserMapper.xml
```

## 데이터베이스 요구사항

> [!IMPORTANT]
> 다음 테이블들이 Oracle DB에 존재해야 합니다:

### TB_SYS_MENU
메뉴 정보를 저장하는 테이블:
- `MENU_ID`: 메뉴 ID (PK)
- `MENU_NM`: 메뉴명
- `MENU_LEVEL`: 메뉴 레벨 (1: 최상위)
- `PARENT_MENU_ID`: 부모 메뉴 ID
- `MENU_URL`: 메뉴 URL
- `MENU_ICON`: 메뉴 아이콘
- `MENU_DESC`: 메뉴 설명
- `SORT_ORDER`: 정렬 순서
- `USE_YN`: 사용 여부 ('Y'/'N')
- `REG_USER_ID`, `REG_DT`, `UPD_USER_ID`, `UPD_DT`: 등록/수정 정보

### TB_SYS_ROLE_MENU
역할별 메뉴 권한 정보:
- `ROLE_ID`: 역할 ID
- `MENU_ID`: 메뉴 ID
- `CAN_READ`: 조회 권한 ('Y'/'N')
- `CAN_WRITE`: 작성 권한 ('Y'/'N')
- `CAN_DELETE`: 삭제 권한 ('Y'/'N')
- `EXPORT_YN`: 내보내기 권한 ('Y'/'N')
- `USE_YN`: 사용 여부 ('Y'/'N')

## 다음 단계

1. **데이터베이스 테이블 생성**: info 폴더의 "로지신해_DB테이블명세서.xlsx"를 참고하여 필요한 테이블을 생성하세요.

2. **초기 데이터 입력**: 시스템 메뉴와 역할-메뉴 매핑 데이터를 입력하세요.

3. **API 테스트**: Postman이나 다른 도구로 API 엔드포인트를 테스트하세요.

4. **Security 설정 확인**: `/api/v1/admin/**` 경로가 관리자 권한으로만 접근 가능하도록 SecurityConfig를 확인하세요.
