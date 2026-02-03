# Backend Menu 기능 통합 계획

backend 폴더의 Menu 관리 기능을 lgsh 프로젝트에 통합합니다.

## User Review Required

> [!IMPORTANT]
> 다음 사항들을 확인해주세요:
> 
> 1. **패키지 구조**: Menu 기능을 `com.lgsh.credit.menu` 패키지에 추가할 예정입니다.
> 2. **API Response 통일**: backend의 ApiResponse는 `success(data)`, `success(null, code)` 형식을 사용하지만, lgsh의 ApiResponse는 `success(code, message, data)` 형식입니다. lgsh의 방식을 유지하면서 backend 코드를 수정합니다.
> 3. **데이터베이스 테이블**: `TB_SYS_MENU`, `TB_SYS_ROLE_MENU` 테이블이 Oracle DB에 존재해야 합니다.

## Proposed Changes

### Menu Domain Package

Menu 관련 기능을 모두 `com.lgsh.credit.menu` 패키지 아래에 추가합니다.

---

#### [NEW] [MenuDTO.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/dto/MenuDTO.java)

backend의 MenuDTO를 그대로 가져옵니다. 패키지명만 `com.lgsh.credit.menu.dto`로 변경합니다.

---

#### [NEW] [MenuMapper.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/mapper/MenuMapper.java)

backend의 MenuMapper 인터페이스를 그대로 가져옵니다. 패키지명만 `com.lgsh.credit.menu.mapper`로 변경합니다.

---

#### [NEW] [MenuMapper.xml](file:///c:/workspace/Project_spring/lgsh/src/main/resources/mapper/menu/MenuMapper.xml)

backend의 MenuMapper.xml을 `resources/mapper/menu/` 디렉토리에 추가합니다. namespace를 `com.lgsh.credit.menu.mapper.MenuMapper`로 변경합니다.

---

#### [NEW] [MenuService.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/service/MenuService.java)

backend의 MenuService를 그대로 가져옵니다. 패키지명만 `com.lgsh.credit.menu.service`로 변경합니다.

---

#### [NEW] [MenuController.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/credit/menu/controller/MenuController.java)

backend의 MenuController를 lgsh의 ApiResponse 형식에 맞게 수정합니다:
- 패키지명: `com.lgsh.credit.menu.controller`
- ApiResponse 사용 방식을 lgsh 형식으로 변경
- 에러 코드를 ErrorCode enum을 사용하도록 변경

---

### Global Configuration Updates

#### [MODIFY] [ErrorCode.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/global/common/exception/ErrorCode.java)

Menu 관련 에러 코드를 추가합니다:
- `MENU_NOT_FOUND`: 메뉴를 찾을 수 없음
- `DUPLICATE_MENU_ID`: 중복된 메뉴 ID
- `MENU_HAS_CHILDREN`: 하위 메뉴가 존재하여 삭제 불가
- `NO_ROLE_INFO`: 권한 정보가 없음

---

#### [MODIFY] [ApiResponse.java](file:///c:/workspace/Project_spring/lgsh/src/main/java/com/lgsh/global/common/response/ApiResponse.java)

편의성을 위해 추가 팩토리 메서드를 제공합니다:
- `success(T data)`: 데이터만으로 성공 응답 생성 (code: "SUCCESS", message: "성공")
- `success(T data, String code)`: 데이터와 코드로 성공 응답 생성

## Verification Plan

### 코드 검증
1. 모든 파일이 올바른 패키지 구조에 생성되었는지 확인
2. import 문이 올바른지 확인
3. 컴파일 에러가 없는지 확인

### 명세서 확인
1. info 폴더의 "로지신해_REST_API명세서_20260113.xlsx" 파일에서 Menu API 명세 확인
2. info 폴더의 "로지신해_DB테이블명세서.xlsx" 파일에서 TB_SYS_MENU, TB_SYS_ROLE_MENU 테이블 구조 확인
