-- =============================================================================
-- 원청사 설정(라이선스) 관리 Stored Procedure
-- 작성일: 2026-01-28
-- =============================================================================

-- =============================================================================
-- 1. SP_COMPANY_SETTINGS_LIST: 원청사 설정 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_SETTINGS_LIST (
    P_KEYWORD           IN  VARCHAR2,       -- 검색어 (원청사명, 사업자번호)
    P_COMPANY_TYPE      IN  VARCHAR2,       -- 원청사 유형 필터
    P_CONTRACT_STATUS   IN  VARCHAR2,       -- 계약상태 필터
    P_USE_YN            IN  VARCHAR2,       -- 사용여부 필터
    P_PAGE              IN  NUMBER,         -- 페이지 번호 (0부터)
    P_SIZE              IN  NUMBER,         -- 페이지 크기
    P_RESULT            OUT SYS_REFCURSOR,  -- 결과 커서
    P_TOTAL_COUNT       OUT NUMBER          -- 전체 건수
) AS
    V_OFFSET NUMBER;
    V_SIZE NUMBER;
BEGIN
    -- 페이징 계산
    V_SIZE := NVL(P_SIZE, 100);
    V_OFFSET := NVL(P_PAGE, 0) * V_SIZE;

    -- 전체 건수 조회
    SELECT COUNT(*)
    INTO P_TOTAL_COUNT
    FROM TB_COMPANY C
    WHERE 1=1
      AND (P_KEYWORD IS NULL OR (C.COMPANY_NM LIKE '%' || P_KEYWORD || '%' OR C.BUSINESS_NO LIKE '%' || P_KEYWORD || '%'))
      AND (P_COMPANY_TYPE IS NULL OR C.COMPANY_TYPE = P_COMPANY_TYPE)
      AND (P_CONTRACT_STATUS IS NULL OR C.CONTRACT_STATUS = P_CONTRACT_STATUS)
      AND (P_USE_YN IS NULL OR C.USE_YN = P_USE_YN);

    -- 목록 조회
    OPEN P_RESULT FOR
        SELECT *
        FROM (
            SELECT
                ROWNUM AS RNUM,
                T.*
            FROM (
                SELECT
                    C.COMPANY_ID,
                    C.COMPANY_NM,
                    C.COMPANY_TYPE,
                    (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR
                     WHERE MAJOR_CODE = 'COMPANY_TYPE' AND MINOR_CODE = C.COMPANY_TYPE AND USE_YN = 'Y') AS COMPANY_TYPE_NM,
                    C.CONTRACT_STATUS,
                    (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR
                     WHERE MAJOR_CODE = 'CONTRACT_STATUS' AND MINOR_CODE = C.CONTRACT_STATUS AND USE_YN = 'Y') AS CONTRACT_STATUS_NM,
                    C.USE_YN,
                    NVL((SELECT TO_NUMBER(CONFIG_VALUE) FROM TB_COMPANY_CONFIG
                         WHERE COMPANY_ID = C.COMPANY_ID AND CONFIG_KEY = 'MAX_USERS' AND USE_YN = 'Y'), 50) AS MAX_USERS,
                    (SELECT COUNT(*) FROM TB_USER
                     WHERE COMPANY_ID = C.COMPANY_ID AND USE_YN = 'Y') AS CURRENT_USERS,
                    TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
                    TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
                FROM TB_COMPANY C
                WHERE 1=1
                  AND (P_KEYWORD IS NULL OR (C.COMPANY_NM LIKE '%' || P_KEYWORD || '%' OR C.BUSINESS_NO LIKE '%' || P_KEYWORD || '%'))
                  AND (P_COMPANY_TYPE IS NULL OR C.COMPANY_TYPE = P_COMPANY_TYPE)
                  AND (P_CONTRACT_STATUS IS NULL OR C.CONTRACT_STATUS = P_CONTRACT_STATUS)
                  AND (P_USE_YN IS NULL OR C.USE_YN = P_USE_YN)
                ORDER BY C.COMPANY_ID ASC
            ) T
            WHERE ROWNUM <= V_OFFSET + V_SIZE
        )
        WHERE RNUM > V_OFFSET;

EXCEPTION
    WHEN OTHERS THEN
        P_TOTAL_COUNT := 0;
        OPEN P_RESULT FOR SELECT NULL FROM DUAL WHERE 1=0;
        RAISE;
END SP_COMPANY_SETTINGS_LIST;
/

-- =============================================================================
-- 2. SP_COMPANY_LICENSE_GET: 원청사 라이선스 정보 단건 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_LICENSE_GET (
    P_COMPANY_ID    IN  VARCHAR2,       -- 원청사 ID
    P_RESULT        OUT SYS_REFCURSOR,  -- 결과 커서
    P_RESULT_CODE   OUT NUMBER,         -- 결과 코드 (1: 성공, -2: 원청사 없음)
    P_RESULT_MSG    OUT VARCHAR2        -- 결과 메시지
) AS
    V_COUNT NUMBER;
BEGIN
    -- 원청사 존재 여부 확인
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_COMPANY
    WHERE COMPANY_ID = P_COMPANY_ID;

    IF V_COUNT = 0 THEN
        P_RESULT_CODE := -2;
        P_RESULT_MSG := '원청사를 찾을 수 없습니다.';
        OPEN P_RESULT FOR SELECT NULL FROM DUAL WHERE 1=0;
        RETURN;
    END IF;

    -- 라이선스 정보 조회
    OPEN P_RESULT FOR
        SELECT
            C.COMPANY_ID,
            C.COMPANY_NM,
            C.COMPANY_TYPE,
            (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR
             WHERE MAJOR_CODE = 'COMPANY_TYPE' AND MINOR_CODE = C.COMPANY_TYPE AND USE_YN = 'Y') AS COMPANY_TYPE_NM,
            C.CONTRACT_STATUS,
            (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR
             WHERE MAJOR_CODE = 'CONTRACT_STATUS' AND MINOR_CODE = C.CONTRACT_STATUS AND USE_YN = 'Y') AS CONTRACT_STATUS_NM,
            C.USE_YN,
            NVL((SELECT TO_NUMBER(CONFIG_VALUE) FROM TB_COMPANY_CONFIG
                 WHERE COMPANY_ID = C.COMPANY_ID AND CONFIG_KEY = 'MAX_USERS' AND USE_YN = 'Y'), 50) AS MAX_USERS,
            (SELECT COUNT(*) FROM TB_USER
             WHERE COMPANY_ID = C.COMPANY_ID AND USE_YN = 'Y') AS CURRENT_USERS,
            CC.CONFIG_SEQ,
            CC.CONFIG_TYPE,
            CC.CONFIG_KEY,
            CC.CONFIG_VALUE,
            CC.CONFIG_DESC,
            TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
            TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
        FROM TB_COMPANY C
        LEFT JOIN TB_COMPANY_CONFIG CC
          ON C.COMPANY_ID = CC.COMPANY_ID AND CC.CONFIG_KEY = 'MAX_USERS' AND CC.USE_YN = 'Y'
        WHERE C.COMPANY_ID = P_COMPANY_ID;

    P_RESULT_CODE := 1;
    P_RESULT_MSG := '조회 성공';

EXCEPTION
    WHEN OTHERS THEN
        P_RESULT_CODE := -99;
        P_RESULT_MSG := 'DB 오류: ' || SQLERRM;
        OPEN P_RESULT FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_COMPANY_LICENSE_GET;
/

-- =============================================================================
-- 3. SP_COMPANY_LICENSE_UPDATE: 원청사 라이선스 정보 수정
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_LICENSE_UPDATE (
    P_COMPANY_ID    IN  VARCHAR2,       -- 원청사 ID
    P_MAX_USERS     IN  NUMBER,         -- 최대 사용자 수
    P_UPD_USER_ID   IN  VARCHAR2,       -- 수정자 ID
    P_RESULT_CODE   OUT NUMBER,         -- 결과 코드 (1: 성공, -2: 원청사 없음, -3: 현재 사용자보다 작음)
    P_RESULT_MSG    OUT VARCHAR2        -- 결과 메시지
) AS
    V_COUNT NUMBER;
    V_CURRENT_USERS NUMBER;
    V_CONFIG_SEQ NUMBER;
BEGIN
    -- 원청사 존재 여부 확인
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_COMPANY
    WHERE COMPANY_ID = P_COMPANY_ID;

    IF V_COUNT = 0 THEN
        P_RESULT_CODE := -2;
        P_RESULT_MSG := '원청사를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 현재 사용자 수 조회
    SELECT COUNT(*) INTO V_CURRENT_USERS
    FROM TB_USER
    WHERE COMPANY_ID = P_COMPANY_ID
      AND USE_YN = 'Y';

    -- 최대 사용자 수가 현재 사용자 수보다 작은지 확인
    IF P_MAX_USERS < V_CURRENT_USERS THEN
        P_RESULT_CODE := -3;
        P_RESULT_MSG := '현재 사용자 수(' || V_CURRENT_USERS || '명)보다 작게 설정할 수 없습니다.';
        RETURN;
    END IF;

    -- 기존 설정 존재 여부 확인
    SELECT CONFIG_SEQ INTO V_CONFIG_SEQ
    FROM TB_COMPANY_CONFIG
    WHERE COMPANY_ID = P_COMPANY_ID
      AND CONFIG_KEY = 'MAX_USERS';

    -- 기존 설정 수정
    UPDATE TB_COMPANY_CONFIG
    SET CONFIG_VALUE = TO_CHAR(P_MAX_USERS),
        UPD_USER_ID = P_UPD_USER_ID,
        UPD_DT = SYSDATE
    WHERE CONFIG_SEQ = V_CONFIG_SEQ;

    P_RESULT_CODE := 1;
    P_RESULT_MSG := '라이선스 정보가 수정되었습니다.';

    COMMIT;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        -- 설정이 없으면 새로 등록
        INSERT INTO TB_COMPANY_CONFIG (
            CONFIG_SEQ, COMPANY_ID, CONFIG_TYPE, CONFIG_KEY, CONFIG_VALUE, CONFIG_DESC,
            USE_YN, REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
        ) VALUES (
            SEQ_COMPANY_CONFIG.NEXTVAL, P_COMPANY_ID, 'LICENSE', 'MAX_USERS', TO_CHAR(P_MAX_USERS),
            '최대 사용자 수',
            'Y', P_UPD_USER_ID, SYSDATE, P_UPD_USER_ID, SYSDATE
        );

        P_RESULT_CODE := 1;
        P_RESULT_MSG := '라이선스 정보가 등록되었습니다.';

        COMMIT;
    WHEN OTHERS THEN
        ROLLBACK;
        P_RESULT_CODE := -99;
        P_RESULT_MSG := 'DB 오류: ' || SQLERRM;
END SP_COMPANY_LICENSE_UPDATE;
/

-- =============================================================================
-- 4. SP_COMPANY_LICENSE_CHECK: 사용자 등록 전 라이선스 체크
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_LICENSE_CHECK (
    P_COMPANY_ID    IN  VARCHAR2,       -- 원청사 ID
    P_RESULT_CODE   OUT NUMBER,         -- 결과 코드 (1: 등록가능, -2: 원청사 없음, -3: 라이선스 초과)
    P_RESULT_MSG    OUT VARCHAR2,       -- 결과 메시지
    P_MAX_USERS     OUT NUMBER,         -- 최대 사용자 수
    P_CURRENT_USERS OUT NUMBER          -- 현재 사용자 수
) AS
    V_COUNT NUMBER;
BEGIN
    -- 원청사 존재 여부 확인
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_COMPANY
    WHERE COMPANY_ID = P_COMPANY_ID;

    IF V_COUNT = 0 THEN
        P_RESULT_CODE := -2;
        P_RESULT_MSG := '원청사를 찾을 수 없습니다.';
        P_MAX_USERS := 0;
        P_CURRENT_USERS := 0;
        RETURN;
    END IF;

    -- 최대 사용자 수 조회
    SELECT NVL((SELECT TO_NUMBER(CONFIG_VALUE) FROM TB_COMPANY_CONFIG
                WHERE COMPANY_ID = P_COMPANY_ID AND CONFIG_KEY = 'MAX_USERS' AND USE_YN = 'Y'), 50)
    INTO P_MAX_USERS
    FROM DUAL;

    -- 현재 사용자 수 조회
    SELECT COUNT(*)
    INTO P_CURRENT_USERS
    FROM TB_USER
    WHERE COMPANY_ID = P_COMPANY_ID
      AND USE_YN = 'Y';

    -- 라이선스 초과 여부 확인
    IF P_CURRENT_USERS >= P_MAX_USERS THEN
        P_RESULT_CODE := -3;
        P_RESULT_MSG := '최대 사용자 수(' || P_MAX_USERS || '명)를 초과하여 등록할 수 없습니다. 현재: ' || P_CURRENT_USERS || '명';
        RETURN;
    END IF;

    P_RESULT_CODE := 1;
    P_RESULT_MSG := '사용자 등록이 가능합니다. 잔여: ' || (P_MAX_USERS - P_CURRENT_USERS) || '명';

EXCEPTION
    WHEN OTHERS THEN
        P_RESULT_CODE := -99;
        P_RESULT_MSG := 'DB 오류: ' || SQLERRM;
        P_MAX_USERS := 0;
        P_CURRENT_USERS := 0;
END SP_COMPANY_LICENSE_CHECK;
/

-- 권한 부여
GRANT EXECUTE ON SP_COMPANY_SETTINGS_LIST TO PUBLIC;
GRANT EXECUTE ON SP_COMPANY_LICENSE_GET TO PUBLIC;
GRANT EXECUTE ON SP_COMPANY_LICENSE_UPDATE TO PUBLIC;
GRANT EXECUTE ON SP_COMPANY_LICENSE_CHECK TO PUBLIC;

COMMIT;
