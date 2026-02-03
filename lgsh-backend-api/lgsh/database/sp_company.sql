-- =============================================================================
-- 원청사 관리 Stored Procedures
-- TB_COMPANY
-- =============================================================================

-- =============================================================================
-- 1. SP_COMPANY_GET_LIST: 원청사 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_GET_LIST(
    p_keyword           IN  VARCHAR2,
    p_company_type      IN  VARCHAR2,
    p_contract_status   IN  VARCHAR2,
    p_use_yn            IN  VARCHAR2,
    p_page              IN  NUMBER,
    p_size              IN  NUMBER,
    p_result            OUT SYS_REFCURSOR,
    p_total_count       OUT NUMBER
) AS
    v_offset NUMBER;
BEGIN
    -- 페이징 offset 계산
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(1)
    INTO p_total_count
    FROM TB_COMPANY C
    WHERE (p_keyword IS NULL OR
           UPPER(C.COMPANY_ID) LIKE '%' || UPPER(p_keyword) || '%' OR
           UPPER(C.COMPANY_NM) LIKE '%' || UPPER(p_keyword) || '%' OR
           UPPER(C.BUSINESS_NO) LIKE '%' || UPPER(p_keyword) || '%')
      AND (p_company_type IS NULL OR C.COMPANY_TYPE = p_company_type)
      AND (p_contract_status IS NULL OR C.CONTRACT_STATUS = p_contract_status)
      AND (p_use_yn IS NULL OR C.USE_YN = p_use_yn);

    -- 목록 조회
    OPEN p_result FOR
        SELECT *
        FROM (
            SELECT
                C.COMPANY_ID,
                C.COMPANY_NM,
                C.COMPANY_TYPE,
                (SELECT M.MINOR_CODE_NM FROM TB_CMN_CODE_MINOR M
                 WHERE M.MAJOR_CODE = 'COMPANY_TYPE' AND M.MINOR_CODE = C.COMPANY_TYPE) AS COMPANY_TYPE_NM,
                C.BUSINESS_NO,
                C.CEO_NM,
                C.TEL_NO,
                C.EMAIL,
                C.ADDRESS,
                C.DB_CONNECTION_INFO,
                C.SERVICE_URL,
                TO_CHAR(C.CONTRACT_START_DT, 'YYYY-MM-DD') AS CONTRACT_START_DT,
                TO_CHAR(C.CONTRACT_END_DT, 'YYYY-MM-DD') AS CONTRACT_END_DT,
                C.CONTRACT_STATUS,
                (SELECT M.MINOR_CODE_NM FROM TB_CMN_CODE_MINOR M
                 WHERE M.MAJOR_CODE = 'CONTRACT_STATUS' AND M.MINOR_CODE = C.CONTRACT_STATUS) AS CONTRACT_STATUS_NM,
                C.USE_YN,
                C.REG_USER_ID,
                TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
                C.UPD_USER_ID,
                TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT,
                ROW_NUMBER() OVER (ORDER BY C.REG_DT DESC, C.COMPANY_ID) AS RN
            FROM TB_COMPANY C
            WHERE (p_keyword IS NULL OR
                   UPPER(C.COMPANY_ID) LIKE '%' || UPPER(p_keyword) || '%' OR
                   UPPER(C.COMPANY_NM) LIKE '%' || UPPER(p_keyword) || '%' OR
                   UPPER(C.BUSINESS_NO) LIKE '%' || UPPER(p_keyword) || '%')
              AND (p_company_type IS NULL OR C.COMPANY_TYPE = p_company_type)
              AND (p_contract_status IS NULL OR C.CONTRACT_STATUS = p_contract_status)
              AND (p_use_yn IS NULL OR C.USE_YN = p_use_yn)
        )
        WHERE RN > v_offset AND RN <= v_offset + p_size;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_COMPANY_GET_LIST;
/

-- =============================================================================
-- 2. SP_COMPANY_GET_DETAIL: 원청사 상세 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_GET_DETAIL(
    p_company_id    IN  VARCHAR2,
    p_result        OUT SYS_REFCURSOR,
    p_result_code   OUT NUMBER
) AS
    v_count NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_COMPANY
    WHERE COMPANY_ID = p_company_id;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
        RETURN;
    END IF;

    -- 상세 조회
    OPEN p_result FOR
        SELECT
            C.COMPANY_ID,
            C.COMPANY_NM,
            C.COMPANY_TYPE,
            (SELECT M.MINOR_CODE_NM FROM TB_CMN_CODE_MINOR M
             WHERE M.MAJOR_CODE = 'COMPANY_TYPE' AND M.MINOR_CODE = C.COMPANY_TYPE) AS COMPANY_TYPE_NM,
            C.BUSINESS_NO,
            C.CEO_NM,
            C.TEL_NO,
            C.EMAIL,
            C.ADDRESS,
            C.DB_CONNECTION_INFO,
            C.SERVICE_URL,
            TO_CHAR(C.CONTRACT_START_DT, 'YYYY-MM-DD') AS CONTRACT_START_DT,
            TO_CHAR(C.CONTRACT_END_DT, 'YYYY-MM-DD') AS CONTRACT_END_DT,
            C.CONTRACT_STATUS,
            (SELECT M.MINOR_CODE_NM FROM TB_CMN_CODE_MINOR M
             WHERE M.MAJOR_CODE = 'CONTRACT_STATUS' AND M.MINOR_CODE = C.CONTRACT_STATUS) AS CONTRACT_STATUS_NM,
            C.USE_YN,
            C.REG_USER_ID,
            TO_CHAR(C.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
            C.UPD_USER_ID,
            TO_CHAR(C.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
        FROM TB_COMPANY C
        WHERE C.COMPANY_ID = p_company_id;

    p_result_code := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        p_result_code := 0; -- 실패
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_COMPANY_GET_DETAIL;
/

-- =============================================================================
-- 3. SP_COMPANY_INSERT: 원청사 등록
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_INSERT(
    p_company_id        IN  VARCHAR2,
    p_company_nm        IN  VARCHAR2,
    p_company_type      IN  VARCHAR2,
    p_business_no       IN  VARCHAR2,
    p_ceo_nm            IN  VARCHAR2,
    p_tel_no            IN  VARCHAR2,
    p_email             IN  VARCHAR2,
    p_address           IN  VARCHAR2,
    p_db_connection_info IN VARCHAR2,
    p_service_url       IN  VARCHAR2,
    p_contract_start_dt IN  VARCHAR2,  -- YYYY-MM-DD 형식
    p_contract_end_dt   IN  VARCHAR2,  -- YYYY-MM-DD 형식
    p_contract_status   IN  VARCHAR2,  -- ACTIVE/EXPIRED/WAITING
    p_use_yn            IN  VARCHAR2,
    p_reg_user_id       IN  VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
) AS
    v_count NUMBER;
BEGIN
    -- 원청사 ID 중복 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_COMPANY
    WHERE UPPER(COMPANY_ID) = UPPER(p_company_id);

    IF v_count > 0 THEN
        p_result_code := -1; -- 중복
        p_result_msg := '이미 존재하는 원청사 ID입니다.';
        RETURN;
    END IF;

    -- 사업자번호 중복 체크 (사업자번호가 있는 경우)
    IF p_business_no IS NOT NULL THEN
        SELECT COUNT(1) INTO v_count
        FROM TB_COMPANY
        WHERE BUSINESS_NO = p_business_no;

        IF v_count > 0 THEN
            p_result_code := -6; -- 사업자번호 중복
            p_result_msg := '이미 등록된 사업자번호입니다.';
            RETURN;
        END IF;
    END IF;

    -- 등록
    INSERT INTO TB_COMPANY (
        COMPANY_ID, COMPANY_NM, COMPANY_TYPE, BUSINESS_NO, CEO_NM,
        TEL_NO, EMAIL, ADDRESS, DB_CONNECTION_INFO, SERVICE_URL,
        CONTRACT_START_DT, CONTRACT_END_DT, CONTRACT_STATUS, USE_YN,
        REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        UPPER(p_company_id),
        p_company_nm,
        p_company_type,
        p_business_no,
        p_ceo_nm,
        p_tel_no,
        p_email,
        p_address,
        p_db_connection_info,
        p_service_url,
        CASE WHEN p_contract_start_dt IS NOT NULL THEN TO_DATE(p_contract_start_dt, 'YYYY-MM-DD') ELSE NULL END,
        CASE WHEN p_contract_end_dt IS NOT NULL THEN TO_DATE(p_contract_end_dt, 'YYYY-MM-DD') ELSE NULL END,
        NVL(p_contract_status, 'ACTIVE'),  -- 계약상태 (기본값 ACTIVE)
        NVL(p_use_yn, 'Y'),
        p_reg_user_id,
        SYSDATE,
        p_reg_user_id,
        SYSDATE
    );

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '원청사가 등록되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '원청사 등록 중 오류가 발생했습니다: ' || SQLERRM;
END SP_COMPANY_INSERT;
/

-- =============================================================================
-- 4. SP_COMPANY_UPDATE: 원청사 수정
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_UPDATE(
    p_company_id        IN  VARCHAR2,
    p_company_nm        IN  VARCHAR2,
    p_company_type      IN  VARCHAR2,
    p_business_no       IN  VARCHAR2,
    p_ceo_nm            IN  VARCHAR2,
    p_tel_no            IN  VARCHAR2,
    p_email             IN  VARCHAR2,
    p_address           IN  VARCHAR2,
    p_db_connection_info IN VARCHAR2,
    p_service_url       IN  VARCHAR2,
    p_contract_start_dt IN  VARCHAR2,  -- YYYY-MM-DD 형식
    p_contract_end_dt   IN  VARCHAR2,  -- YYYY-MM-DD 형식
    p_contract_status   IN  VARCHAR2,
    p_use_yn            IN  VARCHAR2,
    p_upd_user_id       IN  VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
) AS
    v_count NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_COMPANY
    WHERE COMPANY_ID = p_company_id;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        p_result_msg := '원청사 정보를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 사업자번호 중복 체크 (사업자번호가 있고, 다른 원청사에서 사용 중인 경우)
    IF p_business_no IS NOT NULL THEN
        SELECT COUNT(1) INTO v_count
        FROM TB_COMPANY
        WHERE BUSINESS_NO = p_business_no
          AND COMPANY_ID != p_company_id;

        IF v_count > 0 THEN
            p_result_code := -6; -- 사업자번호 중복
            p_result_msg := '이미 등록된 사업자번호입니다.';
            RETURN;
        END IF;
    END IF;

    -- 수정
    UPDATE TB_COMPANY
    SET COMPANY_NM = NVL(p_company_nm, COMPANY_NM),
        COMPANY_TYPE = NVL(p_company_type, COMPANY_TYPE),
        BUSINESS_NO = p_business_no,
        CEO_NM = p_ceo_nm,
        TEL_NO = p_tel_no,
        EMAIL = p_email,
        ADDRESS = p_address,
        DB_CONNECTION_INFO = p_db_connection_info,
        SERVICE_URL = p_service_url,
        CONTRACT_START_DT = CASE WHEN p_contract_start_dt IS NOT NULL THEN TO_DATE(p_contract_start_dt, 'YYYY-MM-DD') ELSE CONTRACT_START_DT END,
        CONTRACT_END_DT = CASE WHEN p_contract_end_dt IS NOT NULL THEN TO_DATE(p_contract_end_dt, 'YYYY-MM-DD') ELSE CONTRACT_END_DT END,
        CONTRACT_STATUS = NVL(p_contract_status, CONTRACT_STATUS),
        USE_YN = NVL(p_use_yn, USE_YN),
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE COMPANY_ID = p_company_id;

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '원청사 정보가 수정되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '원청사 수정 중 오류가 발생했습니다: ' || SQLERRM;
END SP_COMPANY_UPDATE;
/

-- =============================================================================
-- 5. SP_COMPANY_DELETE: 원청사 삭제 (논리 삭제)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_COMPANY_DELETE(
    p_company_id    IN  VARCHAR2,
    p_del_user_id   IN  VARCHAR2,
    p_result_code   OUT NUMBER,
    p_result_msg    OUT VARCHAR2
) AS
    v_count NUMBER;
    v_user_count NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_COMPANY
    WHERE COMPANY_ID = p_company_id;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        p_result_msg := '원청사 정보를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 소속 사용자 체크 (활성 사용자가 있는지)
    SELECT COUNT(1) INTO v_user_count
    FROM TB_USER
    WHERE COMPANY_ID = p_company_id
      AND USE_YN = 'Y';

    IF v_user_count > 0 THEN
        p_result_code := -7; -- 소속 사용자 존재
        p_result_msg := '소속된 사용자가 ' || v_user_count || '명 있어 삭제할 수 없습니다.';
        RETURN;
    END IF;

    -- 논리 삭제 (USE_YN = 'N')
    UPDATE TB_COMPANY
    SET USE_YN = 'N',
        UPD_USER_ID = p_del_user_id,
        UPD_DT = SYSDATE
    WHERE COMPANY_ID = p_company_id;

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '원청사가 삭제되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '원청사 삭제 중 오류가 발생했습니다: ' || SQLERRM;
END SP_COMPANY_DELETE;
/

-- =============================================================================
-- 권한 부여 (필요시)
-- =============================================================================
-- GRANT EXECUTE ON SP_COMPANY_GET_LIST TO PUBLIC;
-- GRANT EXECUTE ON SP_COMPANY_GET_DETAIL TO PUBLIC;
-- GRANT EXECUTE ON SP_COMPANY_INSERT TO PUBLIC;
-- GRANT EXECUTE ON SP_COMPANY_UPDATE TO PUBLIC;
-- GRANT EXECUTE ON SP_COMPANY_DELETE TO PUBLIC;
