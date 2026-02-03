package com.lgsh.global.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * [Global Common] 시스템 표준 에러 메시지 코드
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // --- 공통 (CMN) ---
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CMN_000", "서버 내부 오류가 발생했습니다."),
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "ERR_CMN_001", "올바르지 않은 입력값입니다."),

    // --- 인증/권한 (AUTH) ---
    LOGIN_INPUT_INVALID(HttpStatus.BAD_REQUEST, "ERR_AUTH_001", "이메일 또는 비밀번호 형식이 올바르지 않습니다."),
    AUTH_FAILED(HttpStatus.UNAUTHORIZED, "ERR_AUTH_002", "아이디 또는 비밀번호가 일치하지 않습니다."),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "ERR_AUTH_003", "계정이 잠겨있습니다. 관리자에게 문의하세요."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "ERR_AUTH_004", "토큰이 만료되었습니다."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "ERR_AUTH_005", "유효하지 않은 토큰입니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "ERR_AUTH_006", "접근 권한이 없습니다."),

    // 1. [메뉴판 정의] 우리가 쓸 에러들을 미리 다 정의해 둡니다.
    // 형식: 이름(HTTP상태, "에러코드", "메시지")
    // --- 사용자 (USER) ---
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_USER_001", "사용자를 찾을 수 없습니다."),
    DUPLICATE_USER_ID(HttpStatus.CONFLICT, "ERR_USER_002", "이미 존재하는 아이디입니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "ERR_USER_003", "이미 사용 중인 이메일입니다."),

    // --- 메뉴 (MENU) ---
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_MENU_001", "??? ?? ? ????."),
    MENU_HAS_CHILDREN(HttpStatus.BAD_REQUEST, "ERR_MENU_002", "?? ??? ???? ??? ? ????."),
    MENU_CYCLE_DETECTED(HttpStatus.BAD_REQUEST, "ERR_MENU_003", "?? ??? ?? ?? ?? ??? ??? ? ????."),
    NO_ROLE_INFO(HttpStatus.BAD_REQUEST, "ERR_MENU_004", "?? ??? ????."),
    DUPLICATE_MENU_ID(HttpStatus.CONFLICT, "ERR_MENU_005", "?? ???? ?? ID???."),

    // --- 관리그룹 (PSN_GRP) ---
    PERSON_GRP_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_PSN_GRP_001", "관리그룹을 찾을 수 없습니다."),
    DUPLICATE_PERSON_GRP(HttpStatus.CONFLICT, "ERR_PSN_GRP_002", "이미 존재하는 관리그룹입니다."),
    PERSON_GRP_INSERT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_PSN_GRP_003", "관리그룹 등록에 실패했습니다."),
    PERSON_GRP_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_PSN_GRP_004", "관리그룹 수정에 실패했습니다."),
    PERSON_GRP_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_PSN_GRP_005", "관리그룹 삭제에 실패했습니다."),

    // --- 원청사 (COMPANY) ---
    COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_COMPANY_001", "원청사를 찾을 수 없습니다."),
    DUPLICATE_COMPANY_CODE(HttpStatus.CONFLICT, "ERR_COMPANY_002", "이미 존재하는 원청사 코드입니다."),
    DUPLICATE_COMPANY_ID(HttpStatus.CONFLICT, "ERR_COMPANY_003", "이미 존재하는 원청사 ID입니다."),
    DUPLICATE_BUSINESS_NO(HttpStatus.CONFLICT, "ERR_COMPANY_004", "이미 등록된 사업자번호입니다."),
    COMPANY_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_COMPANY_005", "원청사 등록에 실패했습니다."),
    COMPANY_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_COMPANY_006", "원청사 수정에 실패했습니다."),
    COMPANY_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_COMPANY_007", "원청사 삭제에 실패했습니다."),
    COMPANY_HAS_USERS(HttpStatus.BAD_REQUEST, "ERR_COMPANY_008", "소속된 사용자가 있어 삭제할 수 없습니다."),
    INVALID_CONTRACT_DATE(HttpStatus.BAD_REQUEST, "ERR_COMPANY_009", "계약 종료일은 시작일보다 이후여야 합니다."),

    // --- 공통코드 대분류 (MAJOR_CODE) ---
    MAJOR_CODE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_CODE_001", "대분류 코드를 찾을 수 없습니다."),
    DUPLICATE_MAJOR_CODE(HttpStatus.CONFLICT, "ERR_CODE_002", "이미 존재하는 대분류 코드입니다."),
    MAJOR_CODE_INSERT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_003", "대분류 코드 등록에 실패했습니다."),
    MAJOR_CODE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_004", "대분류 코드 수정에 실패했습니다."),
    MAJOR_CODE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_005", "대분류 코드 삭제에 실패했습니다."),
    MINOR_CODE_EXISTS(HttpStatus.BAD_REQUEST, "ERR_CODE_006", "하위 소분류 코드가 존재하여 삭제할 수 없습니다."),

    // --- 공통코드 소분류 (MINOR_CODE) ---
    MINOR_CODE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_CODE_011", "소분류 코드를 찾을 수 없습니다."),
    DUPLICATE_MINOR_CODE(HttpStatus.CONFLICT, "ERR_CODE_012", "이미 존재하는 소분류 코드입니다."),
    MINOR_CODE_INSERT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_013", "소분류 코드 등록에 실패했습니다."),
    MINOR_CODE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_014", "소분류 코드 수정에 실패했습니다."),
    MINOR_CODE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CODE_015", "소분류 코드 삭제에 실패했습니다."),

    // --- 시스템 코드 제약 ---
    SYSTEM_CODE_CANNOT_MODIFY(HttpStatus.BAD_REQUEST, "ERR_CODE_021", "시스템 코드는 수정할 수 없습니다."),
    SYSTEM_CODE_CANNOT_DELETE(HttpStatus.BAD_REQUEST, "ERR_CODE_022", "시스템 코드는 삭제할 수 없습니다."),

    // --- 코드값 검증 ---
    INVALID_COMPANY_TYPE(HttpStatus.BAD_REQUEST, "ERR_CODE_031", "유효하지 않은 원청사 유형입니다."),
    INVALID_CONTRACT_STATUS(HttpStatus.BAD_REQUEST, "ERR_CODE_032", "유효하지 않은 계약상태입니다."),

    // --- 사용자 CRUD (USER) ---
    USER_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_USER_011", "사용자 등록에 실패했습니다."),
    USER_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_USER_012", "사용자 수정에 실패했습니다."),
    USER_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_USER_013", "사용자 삭제에 실패했습니다."),
    PASSWORD_RESET_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_USER_014", "비밀번호 초기화에 실패했습니다."),
    ACCOUNT_UNLOCK_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_USER_015", "계정 잠금 해제에 실패했습니다."),

    // --- 역할 (ROLE) ---
    ROLE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_ROLE_001", "역할을 찾을 수 없습니다."),

    // --- 메시지 (MSG) ---
    MESSAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_MSG_001", "메시지코드를 찾을 수 없습니다."),
    DUPLICATE_MESSAGE(HttpStatus.CONFLICT, "ERR_MSG_002", "이미 존재하는 메시지코드입니다."),
    MESSAGE_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MSG_003", "메시지 등록에 실패했습니다."),
    MESSAGE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MSG_004", "메시지 수정에 실패했습니다."),
    MESSAGE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MSG_005", "메시지 삭제에 실패했습니다."),

    // --- 환경설정 (CONFIG) ---
    CONFIG_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_CFG_001", "환경설정을 찾을 수 없습니다."),
    DUPLICATE_CONFIG(HttpStatus.CONFLICT, "ERR_CFG_002", "이미 존재하는 설정키입니다."),
    INVALID_CODE(HttpStatus.BAD_REQUEST, "ERR_CFG_003", "존재하지 않는 코드입니다."),
    CONFIG_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CFG_004", "환경설정 등록에 실패했습니다."),
    CONFIG_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CFG_005", "환경설정 수정에 실패했습니다."),
    CONFIG_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_CFG_006", "환경설정 삭제에 실패했습니다."),
    CONFIG_NOT_EDITABLE(HttpStatus.BAD_REQUEST, "ERR_CFG_007", "수정 불가 설정은 삭제할 수 없습니다."),

    // --- 공지사항 (NOTICE) ---
    NOTICE_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_NOT_001", "공지사항 등록에 실패했습니다."),
    NOTICE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_NOT_002", "공지사항 수정에 실패했습니다."),
    NOTICE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_NOT_003", "공지사항 삭제에 실패했습니다."),

    // --- 파일 관리 (FILE) ---
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_FILE_001", "파일을 찾을 수 없습니다."),
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_FILE_002", "파일 업로드에 실패했습니다."),
    FILE_EXTENSION_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "ERR_FILE_003", "허용되지 않는 파일 형식입니다."),
    FILE_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "ERR_FILE_004", "파일 크기가 제한을 초과했습니다."),
    FILE_DELETE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_FILE_005", "파일 삭제에 실패했습니다."),
    FILE_DOWNLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_FILE_006", "파일 다운로드에 실패했습니다."),
    FILE_PATH_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_FILE_007", "파일 저장 경로에 접근할 수 없습니다."),
    FILE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_FILE_008", "파일 정보 수정에 실패했습니다."),

    // --- 배치 관리 (BATCH) ---
    BATCH_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_BATCH_001", "배치 이력을 찾을 수 없습니다."),
    BATCH_TRIGGER_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_BATCH_002", "배치 실행 요청에 실패했습니다."),
    BATCH_ALREADY_RUNNING(HttpStatus.CONFLICT, "ERR_BATCH_003", "이미 실행 중인 배치가 있습니다."),
    BATCH_COMMAND_NOT_FOUND(HttpStatus.BAD_REQUEST, "ERR_BATCH_004", "배치 실행 명령어가 설정되지 않았습니다."),
    BATCH_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_BATCH_005", "배치 상태 업데이트에 실패했습니다."),

    // --- 라이선스 관리 (LICENSE) ---
    LICENSE_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "ERR_LIC_001", "최대 사용자 수를 초과하여 등록할 수 없습니다."),
    LICENSE_INVALID_MAX_USERS(HttpStatus.BAD_REQUEST, "ERR_LIC_002", "현재 사용자 수보다 작게 설정할 수 없습니다."),
    LICENSE_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_LIC_003", "라이선스 정보 수정에 실패했습니다."),
    LICENSE_CHECK_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_LIC_004", "라이선스 체크에 실패했습니다."),

    // --- 계약 관리 (CONTRACT) ---
    CONTRACT_EXPIRED(HttpStatus.FORBIDDEN, "ERR_CONTRACT_001", "계약이 만료되었습니다. 관리자에게 문의하여 계약을 갱신해 주세요."),
    CONTRACT_NOT_STARTED(HttpStatus.FORBIDDEN, "ERR_CONTRACT_002", "계약 시작일 이전입니다. 계약 시작일을 확인해 주세요."),
    CONTRACT_COMPANY_INACTIVE(HttpStatus.FORBIDDEN, "ERR_CONTRACT_003", "비활성화된 원청사입니다. 관리자에게 문의하세요."),

    // --- 모델 관리 (MODEL) ---
    MODEL_NOT_FOUND(HttpStatus.NOT_FOUND, "ERR_MODEL_001", "모델을 찾을 수 없습니다."),
    DUPLICATE_MODEL_NAME(HttpStatus.CONFLICT, "ERR_MODEL_002", "동일한 모델명이 이미 존재합니다."),
    MODEL_CREATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MODEL_003", "모델 등록에 실패했습니다."),
    MODEL_TRAIN_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MODEL_004", "모델 학습에 실패했습니다."),
    MODEL_DEPLOY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MODEL_005", "모델 배포에 실패했습니다."),
    INVALID_MODEL_STATUS(HttpStatus.BAD_REQUEST, "ERR_MODEL_006", "현재 상태에서 수행할 수 없는 작업입니다."),
    INVALID_ALGORITHM_TYPE(HttpStatus.BAD_REQUEST, "ERR_MODEL_007", "유효하지 않은 알고리즘 유형입니다."),
    MODEL_TRAINING_IN_PROGRESS(HttpStatus.CONFLICT, "ERR_MODEL_008", "학습 중인 모델이 있습니다. 완료 후 다시 시도해주세요."),
    MODEL_UPDATE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_MODEL_009", "모델 수정에 실패했습니다."),

    // --- AI 서비스 (AI) ---
    AI_SERVICE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "ERR_AI_001", "AI 서비스 처리 중 오류가 발생했습니다."),
    AI_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "ERR_AI_002", "AI 서비스에 연결할 수 없습니다. 잠시 후 다시 시도해주세요."),
    AI_TRAINING_TIMEOUT(HttpStatus.REQUEST_TIMEOUT, "ERR_AI_003", "AI 학습 요청이 시간 초과되었습니다.");

    // 2. [재료 정의] 각 메뉴가 품고 있어야 할 데이터들
    private final HttpStatus status;
    private final String code;
    private final String message;

    // 3. [생성자] (Lombok @RequiredArgsConstructor가 대신 만들어줌)
    // USER_NOT_FOUND를 쓸 때 (status, code, message)를 세트로 묶어줍니다.
}
