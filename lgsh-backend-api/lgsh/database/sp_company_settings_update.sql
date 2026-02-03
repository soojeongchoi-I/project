-- =============================================================================
-- 원청사 설정 SP 수정 (계약기간 조회/수정 추가)
-- 작성일: 2026-01-28
-- 설명: 원청사 설정 관련 SP에 계약기간(CONTRACT_START_DT, CONTRACT_END_DT) 추가
-- =============================================================================

-- 기존 제약조건 삭제
ALTER TABLE TB_USER DROP CONSTRAINT CK_USER_USE_YN;

-- 새 제약조건 추가 (Y, N, R 허용)
ALTER TABLE TB_USER ADD CONSTRAINT CK_USER_USE_YN CHECK (USE_YN IN ('Y', 'N', 'R'));


-- =============================================================================
-- 1. SP_COMPANY_SETTINGS_LIST - 원청사 설정 목록 조회 (계약기간 컬럼 추가)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_SETTINGS_LIST(
    p_keyword           IN VARCHAR2,
    p_company_type      IN VARCHAR2,
    p_contract_status   IN VARCHAR2,
    p_use_yn            IN VARCHAR2,
    p_page              IN NUMBER,
    p_size              IN NUMBER,
    p_result            OUT SYS_REFCURSOR,
    p_total_count       OUT NUMBER
)
IS
    v_offset NUMBER;
BEGIN
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(*)
    INTO p_total_count
    FROM TB_COMPANY C
    WHERE 1=1
      AND (p_keyword IS NULL OR p_keyword = '' OR
           C.COMPANY_NM LIKE '%' || p_keyword || '%' OR
           C.BUSINESS_NO LIKE '%' || p_keyword || '%')
      AND (p_company_type IS NULL OR p_company_type = '' OR C.COMPANY_TYPE = p_company_type)
      AND (p_contract_status IS NULL OR p_contract_status = '' OR
           CASE
               WHEN C.CONTRACT_START_DT > SYSDATE THEN 'WAITING'
               WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN 'EXPIRED'
               ELSE 'ACTIVE'
           END = p_contract_status)
      AND (p_use_yn IS NULL OR p_use_yn = '' OR C.USE_YN = p_use_yn);

    -- 페이징 목록 조회
    OPEN p_result FOR
        SELECT * FROM (
            SELECT
                ROWNUM AS RN,
                A.*
            FROM (
                SELECT
                    C.COMPANY_ID,
                    C.COMPANY_NM,
                    C.COMPANY_TYPE,
                    (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR WHERE MAJOR_CODE = 'COMPANY_TYPE' AND MINOR_CODE = C.COMPANY_TYPE AND USE_YN = 'Y') AS COMPANY_TYPE_NM,
                    CASE
                        WHEN C.CONTRACT_START_DT > SYSDATE THEN 'WAITING'
                        WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN 'EXPIRED'
                        ELSE 'ACTIVE'
                    END AS CONTRACT_STATUS,
                    CASE
                        WHEN C.CONTRACT_START_DT > SYSDATE THEN '대기'
                        WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN '만료'
                        ELSE '진행중'
                    END AS CONTRACT_STATUS_NM,
                    C.USE_YN,
                    TO_CHAR(C.CONTRACT_START_DT, 'YYYY-MM-DD') AS CONTRACT_START_DT,
                    TO_CHAR(C.CONTRACT_END_DT, 'YYYY-MM-DD') AS CONTRACT_END_DT,
                    CASE
                        WHEN C.CONTRACT_END_DT IS NULL THEN 9999
                        ELSE TRUNC(C.CONTRACT_END_DT - SYSDATE)
                    END AS DAYS_UNTIL_EXPIRY,
                    NVL((SELECT TO_NUMBER(CC.CONFIG_VALUE)
                         FROM TB_COMPANY_CONFIG CC
                         WHERE CC.COMPANY_ID = C.COMPANY_ID
                           AND CC.CONFIG_KEY = 'MAX_USERS'
                           AND CC.USE_YN = 'Y'), 0) AS MAX_USERS,
                    NVL((SELECT COUNT(*)
                         FROM TB_USER U
                         WHERE U.COMPANY_ID = C.COMPANY_ID
                           AND U.USE_YN = 'Y'), 0) AS CURRENT_USERS,
                    TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
                    TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
                FROM TB_COMPANY C
                WHERE 1=1
                  AND (p_keyword IS NULL OR p_keyword = '' OR
                       C.COMPANY_NM LIKE '%' || p_keyword || '%' OR
                       C.BUSINESS_NO LIKE '%' || p_keyword || '%')
                  AND (p_company_type IS NULL OR p_company_type = '' OR C.COMPANY_TYPE = p_company_type)
                  AND (p_contract_status IS NULL OR p_contract_status = '' OR
                       CASE
                           WHEN C.CONTRACT_START_DT > SYSDATE THEN 'WAITING'
                           WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN 'EXPIRED'
                           ELSE 'ACTIVE'
                       END = p_contract_status)
                  AND (p_use_yn IS NULL OR p_use_yn = '' OR C.USE_YN = p_use_yn)
                ORDER BY C.COMPANY_NM ASC
            ) A
            WHERE ROWNUM <= v_offset + p_size
        )
        WHERE RN > v_offset;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT * FROM DUAL WHERE 1=0;
END SP_COMPANY_SETTINGS_LIST;
/


-- =============================================================================
-- 2. SP_COMPANY_LICENSE_GET - 원청사 라이선스 단건 조회 (계약기간 추가)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_LICENSE_GET(
    p_company_id    IN VARCHAR2,
    p_result        OUT SYS_REFCURSOR,
    p_result_code   OUT NUMBER,
    p_result_msg    OUT VARCHAR2
)
IS
    v_exists NUMBER;
BEGIN
    -- 원청사 존재 여부 확인
    SELECT COUNT(*) INTO v_exists
    FROM TB_COMPANY
    WHERE COMPANY_ID = p_company_id;

    IF v_exists = 0 THEN
        p_result_code := -2;
        p_result_msg := '원청사를 찾을 수 없습니다.';
        OPEN p_result FOR SELECT * FROM DUAL WHERE 1=0;
        RETURN;
    END IF;

    -- 라이선스 정보 조회
    OPEN p_result FOR
        SELECT
            C.COMPANY_ID,
            C.COMPANY_NM,
            C.COMPANY_TYPE,
            (SELECT MINOR_CODE_NM FROM TB_CMN_CODE_MINOR WHERE MAJOR_CODE = 'COMPANY_TYPE' AND MINOR_CODE = C.COMPANY_TYPE AND USE_YN = 'Y') AS COMPANY_TYPE_NM,
            CASE
                WHEN C.CONTRACT_START_DT > SYSDATE THEN 'WAITING'
                WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN 'EXPIRED'
                ELSE 'ACTIVE'
            END AS CONTRACT_STATUS,
            CASE
                WHEN C.CONTRACT_START_DT > SYSDATE THEN '대기'
                WHEN C.CONTRACT_END_DT IS NOT NULL AND C.CONTRACT_END_DT < SYSDATE THEN '만료'
                ELSE '진행중'
            END AS CONTRACT_STATUS_NM,
            C.USE_YN,
            TO_CHAR(C.CONTRACT_START_DT, 'YYYY-MM-DD') AS CONTRACT_START_DT,
            TO_CHAR(C.CONTRACT_END_DT, 'YYYY-MM-DD') AS CONTRACT_END_DT,
            CASE
                WHEN C.CONTRACT_END_DT IS NULL THEN 9999
                ELSE TRUNC(C.CONTRACT_END_DT - SYSDATE)
            END AS DAYS_UNTIL_EXPIRY,
            NVL((SELECT TO_NUMBER(CC.CONFIG_VALUE)
                 FROM TB_COMPANY_CONFIG CC
                 WHERE CC.COMPANY_ID = C.COMPANY_ID
                   AND CC.CONFIG_KEY = 'MAX_USERS'
                   AND CC.USE_YN = 'Y'), 0) AS MAX_USERS,
            NVL((SELECT COUNT(*)
                 FROM TB_USER U
                 WHERE U.COMPANY_ID = C.COMPANY_ID
                   AND U.USE_YN = 'Y'), 0) AS CURRENT_USERS,
            TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
            TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
        FROM TB_COMPANY C
        WHERE C.COMPANY_ID = p_company_id;

    p_result_code := 1;
    p_result_msg := '조회 성공';

EXCEPTION
    WHEN OTHERS THEN
        p_result_code := -1;
        p_result_msg := SQLERRM;
        OPEN p_result FOR SELECT * FROM DUAL WHERE 1=0;
END SP_COMPANY_LICENSE_GET;
/


-- =============================================================================
-- 3. SP_COMPANY_LICENSE_UPDATE - 원청사 라이선스 수정 (계약기간 파라미터 추가)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_LICENSE_UPDATE(
    p_company_id        IN VARCHAR2,
    p_max_users         IN NUMBER,
    p_contract_start_dt IN VARCHAR2,  -- YYYY-MM-DD 형식
    p_contract_end_dt   IN VARCHAR2,  -- YYYY-MM-DD 형식, NULL 허용 (무기한)
    p_upd_user_id       IN VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
)
IS
    v_exists NUMBER;
    v_current_users NUMBER;
    v_config_exists NUMBER;
BEGIN
    -- 원청사 존재 여부 확인
    SELECT COUNT(*) INTO v_exists
    FROM TB_COMPANY
    WHERE COMPANY_ID = p_company_id;

    IF v_exists = 0 THEN
        p_result_code := -2;
        p_result_msg := '원청사를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 현재 사용자 수 조회
    SELECT COUNT(*) INTO v_current_users
    FROM TB_USER
    WHERE COMPANY_ID = p_company_id
      AND USE_YN = 'Y';

    -- 최대 사용자 수 검증 (현재 사용자 수보다 작으면 에러)
    IF p_max_users < v_current_users THEN
        p_result_code := -3;
        p_result_msg := '현재 사용자 수(' || v_current_users || '명)보다 작게 설정할 수 없습니다.';
        RETURN;
    END IF;

    -- TB_COMPANY 계약기간 업데이트
    UPDATE TB_COMPANY
    SET CONTRACT_START_DT = CASE
            WHEN p_contract_start_dt IS NOT NULL AND p_contract_start_dt != ''
            THEN TO_DATE(p_contract_start_dt, 'YYYY-MM-DD')
            ELSE CONTRACT_START_DT
        END,
        CONTRACT_END_DT = CASE
            WHEN p_contract_end_dt IS NOT NULL AND p_contract_end_dt != ''
            THEN TO_DATE(p_contract_end_dt, 'YYYY-MM-DD')
            WHEN p_contract_end_dt = '' THEN NULL  -- 빈 문자열이면 무기한(NULL)으로 설정
            ELSE CONTRACT_END_DT
        END,
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE COMPANY_ID = p_company_id;

    -- TB_COMPANY_CONFIG MAX_USERS 업데이트 (없으면 INSERT)
    SELECT COUNT(*) INTO v_config_exists
    FROM TB_COMPANY_CONFIG
    WHERE COMPANY_ID = p_company_id
      AND CONFIG_KEY = 'MAX_USERS';

    IF v_config_exists > 0 THEN
        -- 기존 설정 업데이트
        UPDATE TB_COMPANY_CONFIG
        SET CONFIG_VALUE = TO_CHAR(p_max_users),
            UPD_USER_ID = p_upd_user_id,
            UPD_DT = SYSDATE
        WHERE COMPANY_ID = p_company_id
          AND CONFIG_KEY = 'MAX_USERS';
    ELSE
        -- 새 설정 추가
        INSERT INTO TB_COMPANY_CONFIG (
            CONFIG_SEQ, COMPANY_ID, CONFIG_TYPE, CONFIG_KEY, CONFIG_VALUE,
            CONFIG_DESC, USE_YN, REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
        ) VALUES (
            SEQ_COMPANY_CONFIG.NEXTVAL, p_company_id, 'LICENSE', 'MAX_USERS', TO_CHAR(p_max_users),
            '최대 사용자 수', 'Y', p_upd_user_id, SYSDATE, p_upd_user_id, SYSDATE
        );
    END IF;

    COMMIT;

    p_result_code := 1;
    p_result_msg := '수정 성공';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := -1;
        p_result_msg := SQLERRM;
END SP_COMPANY_LICENSE_UPDATE;
/


-- =============================================================================
-- 완료 메시지
-- =============================================================================
SELECT '원청사 설정 SP 수정 완료' AS RESULT FROM DUAL;

-- =============================================================================
-- 테스트 쿼리
-- =============================================================================
-- DECLARE
--     v_result SYS_REFCURSOR;
--     v_total NUMBER;
--     v_code NUMBER;
--     v_msg VARCHAR2(500);
-- BEGIN
--     -- 목록 조회 테스트
--     SP_COMPANY_SETTINGS_LIST(NULL, NULL, NULL, NULL, 0, 10, v_result, v_total);
--     DBMS_OUTPUT.PUT_LINE('Total Count: ' || v_total);
--
--     -- 단건 조회 테스트
--     SP_COMPANY_LICENSE_GET('COMP001', v_result, v_code, v_msg);
--     DBMS_OUTPUT.PUT_LINE('Code: ' || v_code || ', Msg: ' || v_msg);
--
--     -- 수정 테스트
--     SP_COMPANY_LICENSE_UPDATE('COMP001', 100, '2026-01-01', '2027-12-31', 'admin', v_code, v_msg);
--     DBMS_OUTPUT.PUT_LINE('Code: ' || v_code || ', Msg: ' || v_msg);
-- END;
-- /
