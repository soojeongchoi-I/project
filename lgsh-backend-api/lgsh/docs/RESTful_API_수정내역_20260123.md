# RESTful API 수정 내역

> 작성일: 2026-01-23
> 작성자: 개발팀
> 목적: URI에 동사가 포함된 비RESTful API를 RESTful 방식으로 수정

---

## 1. 개요

### 1.1 RESTful API 원칙
- **URI는 리소스(명사)를 나타냄** - 동사 사용 금지
- **HTTP 메서드가 행위를 표현**
  - `GET` : 조회
  - `POST` : 생성
  - `PUT` : 수정
  - `DELETE` : 삭제

### 1.2 수정 대상
URI에 `/create`, `/update`, `/delete` 등 동사가 포함된 API 엔드포인트

---

## 2. 수정 내역

### 2.1 사용자 관리 (User)

#### Backend - UserController.java
| 수정 전 | 수정 후 | HTTP 메서드 |
|---------|---------|-------------|
| `/api/v1/users/create` | `/api/v1/users` | POST |
| `/api/v1/users/update/{userId}` | `/api/v1/users/{userId}` | PUT |
| `/api/v1/users/delete/{userId}` | `/api/v1/users/{userId}` | DELETE |

**파일 위치:** `src/main/java/com/lgsh/credit/user/controller/UserController.java`

```java
// 수정 전
@PostMapping("/create")
@PutMapping("/update/{userId}")
@DeleteMapping("/delete/{userId}")

// 수정 후
@PostMapping
@PutMapping("/{userId}")
@DeleteMapping("/{userId}")
```

#### Frontend - userService.ts
| 수정 전 | 수정 후 |
|---------|---------|
| `POST /users/create` | `POST /users` |
| `PUT /users/update/${userId}` | `PUT /users/${userId}` |
| `DELETE /users/delete/${userId}` | `DELETE /users/${userId}` |

**파일 위치:** `frontend/src/services/userService.ts`

---

### 2.2 대상자 관리 (Person)

#### Backend - PersonController.java
| 수정 전 | 수정 후 | HTTP 메서드 |
|---------|---------|-------------|
| `/api/v1/persons/create` | `/api/v1/persons` | POST |
| `/api/v1/persons/update/{personId}` | `/api/v1/persons/{personId}` | PUT |
| `/api/v1/persons/delete/{personId}` | `/api/v1/persons/{personId}` | DELETE |

**파일 위치:** `src/main/java/com/lgsh/credit/person/controller/PersonController.java`

```java
// 수정 전
@PostMapping("/create")
@PutMapping("/update/{personId}")
@DeleteMapping("/delete/{personId}")

// 수정 후
@PostMapping
@PutMapping("/{personId}")
@DeleteMapping("/{personId}")
```

#### Frontend - personService.ts
| 수정 전 | 수정 후 |
|---------|---------|
| `POST /persons/create` | `POST /persons` |
| `PUT /persons/update/${personId}` | `PUT /persons/${personId}` |
| `DELETE /persons/delete/${personId}` | `DELETE /persons/${personId}` |

**파일 위치:** `frontend/src/services/personService.ts`

---

## 3. 수정된 파일 목록

### Backend (Spring Boot)
| 파일 경로 | 변경 내용 |
|-----------|----------|
| `src/main/java/com/lgsh/credit/user/controller/UserController.java` | POST, PUT, DELETE 매핑 수정 |
| `src/main/java/com/lgsh/credit/person/controller/PersonController.java` | POST, PUT, DELETE 매핑 수정 |

### Frontend (React + TypeScript)
| 파일 경로 | 변경 내용 |
|-----------|----------|
| `frontend/src/services/userService.ts` | API 호출 경로 수정 |
| `frontend/src/services/personService.ts` | API 호출 경로 수정 |

---

## 4. RESTful 점검 결과 (전체 Controller)

| Controller | 상태 | 비고 |
|------------|------|------|
| UserController | ✅ 수정됨 | CRUD 완료 |
| UserQueryController | ✅ 정상 | 조회 전용 |
| PersonController | ✅ 수정됨 | CRUD 완료 |
| PersonGrpController | ✅ 정상 | - |
| CompanyController | ✅ 정상 | - |
| CommonCodeController | ✅ 정상 | - |
| MenuController | ✅ 정상 | - |
| RoleController | ✅ 정상 | 조회 전용 |
| AuthController | ✅ 정상 | 인증 특수 액션 |
| PublicController | ✅ 정상 | - |

---

## 5. RESTful API 설계 가이드

### 5.1 올바른 예시
```
GET    /api/v1/users              → 사용자 목록 조회
GET    /api/v1/users/{userId}     → 사용자 단건 조회
POST   /api/v1/users              → 사용자 등록
PUT    /api/v1/users/{userId}     → 사용자 수정
DELETE /api/v1/users/{userId}     → 사용자 삭제
```

### 5.2 잘못된 예시 (사용 금지)
```
GET    /api/v1/users/list         → 동사 'list' 포함
POST   /api/v1/users/create       → 동사 'create' 포함
PUT    /api/v1/users/update/{id}  → 동사 'update' 포함
DELETE /api/v1/users/delete/{id}  → 동사 'delete' 포함
```

### 5.3 특수 액션 (허용)
```
PUT    /api/v1/users/{userId}/reset-password  → 비밀번호 초기화
PUT    /api/v1/users/{userId}/unlock          → 계정 잠금 해제
POST   /api/v1/auth/login                     → 로그인
POST   /api/v1/auth/logout                    → 로그아웃
POST   /api/v1/person-grps/batch              → 일괄 등록
```

---

## 6. 주의사항

1. **Frontend/Backend 동시 배포 필요**
   - API 경로가 변경되었으므로 Frontend와 Backend를 동시에 배포해야 합니다.

2. **기존 API 호출 확인**
   - 외부 시스템이나 다른 서비스에서 기존 API를 호출하는 경우 수정이 필요합니다.

3. **테스트 필수**
   - 사용자 등록/수정/삭제 기능 테스트
   - 대상자 등록/수정/삭제 기능 테스트

---

## 7. 참고 자료

- [REST API 설계 가이드](https://restfulapi.net/)
- [HTTP 메서드 정의 (RFC 7231)](https://tools.ietf.org/html/rfc7231)
