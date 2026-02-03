-- =============================================================================
-- 시스템 메시지 관리 Stored Procedures
-- TB_SYS_MESSAGE
-- =============================================================================

-- =============================================================================
-- 1. SP_SYS_MESSAGE_GET_LIST: 메시지 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_SYS_MESSAGE_GET_LIST(
    p_lang_code         IN  VARCHAR2,   -- 언어코드 (KO, EN 등) - 필수
    p_msg_type          IN  VARCHAR2,   -- 메시지유형 (ERROR/SUCCESS/WARNING/INFO)
    p_search_keyword    IN  VARCHAR2,   -- 검색어 (코드, 메시지내용)
    p_use_yn            IN  VARCHAR2,   -- 사용여부
    p_page              IN  NUMBER,
    p_size              IN  NUMBER,
    p_result            OUT SYS_REFCURSOR,
    p_total_count       OUT NUMBER
) AS
    v_offset    NUMBER;
    v_lang_code VARCHAR2(4);
BEGIN
    -- 언어코드 기본값 설정
    v_lang_code := NVL(p_lang_code, 'KO');

    -- 페이징 offset 계산
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(1)
    INTO p_total_count
    FROM TB_SYS_MESSAGE M
    WHERE M.LANG_CODE = v_lang_code
      AND (p_msg_type IS NULL OR M.MSG_TYPE = p_msg_type)
      AND (p_search_keyword IS NULL OR
           UPPER(M.MSG_CODE) LIKE '%' || UPPER(p_search_keyword) || '%' OR
           M.MSG_DESC LIKE '%' || p_search_keyword || '%')
      AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn);

    -- 목록 조회
    OPEN p_result FOR
        SELECT *
        FROM (
            SELECT
                M.MSG_CODE,
                M.LANG_CODE,
                M.MSG_TYPE,
                M.MSG_CATEGORY,
                M.MSG_TITLE,
                M.MSG_DESC,
                M.MSG_PARAMS,
                M.DISPLAY_LOCATION,
                M.RELATED_URL,
                M.USE_YN,
                M.REG_USER_ID,
                TO_CHAR(M.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
                M.UPD_USER_ID,
                TO_CHAR(M.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT,
                ROW_NUMBER() OVER (ORDER BY M.MSG_CODE) AS RN
            FROM TB_SYS_MESSAGE M
            WHERE M.LANG_CODE = v_lang_code
              AND (p_msg_type IS NULL OR M.MSG_TYPE = p_msg_type)
              AND (p_search_keyword IS NULL OR
                   UPPER(M.MSG_CODE) LIKE '%' || UPPER(p_search_keyword) || '%' OR
                   M.MSG_DESC LIKE '%' || p_search_keyword || '%')
              AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn)
        )
        WHERE RN > v_offset AND RN <= v_offset + p_size;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_SYS_MESSAGE_GET_LIST;
/

-- =============================================================================
-- 2. SP_SYS_MESSAGE_GET_DETAIL: 메시지 상세 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_SYS_MESSAGE_GET_DETAIL(
    p_msg_code      IN  VARCHAR2,
    p_lang_code     IN  VARCHAR2,
    p_result        OUT SYS_REFCURSOR,
    p_result_code   OUT NUMBER
) AS
    v_count     NUMBER;
    v_lang_code VARCHAR2(4);
BEGIN
    v_lang_code := NVL(p_lang_code, 'KO');

    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_SYS_MESSAGE
    WHERE MSG_CODE = p_msg_code
      AND LANG_CODE = v_lang_code;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
        RETURN;
    END IF;

    -- 상세 조회
    OPEN p_result FOR
        SELECT
            M.MSG_CODE,
            M.LANG_CODE,
            M.MSG_TYPE,
            M.MSG_CATEGORY,
            M.MSG_TITLE,
            M.MSG_DESC,
            M.MSG_PARAMS,
            M.DISPLAY_LOCATION,
            M.RELATED_URL,
            M.USE_YN,
            M.REG_USER_ID,
            TO_CHAR(M.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
            M.UPD_USER_ID,
            TO_CHAR(M.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
        FROM TB_SYS_MESSAGE M
        WHERE M.MSG_CODE = p_msg_code
          AND M.LANG_CODE = v_lang_code;

    p_result_code := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        p_result_code := 0; -- 실패
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_SYS_MESSAGE_GET_DETAIL;
/

-- =============================================================================
-- 3. SP_SYS_MESSAGE_INSERT: 메시지 등록
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_SYS_MESSAGE_INSERT(
    p_msg_code          IN  VARCHAR2,
    p_lang_code         IN  VARCHAR2,
    p_msg_type          IN  VARCHAR2,
    p_msg_category      IN  VARCHAR2,
    p_msg_title         IN  VARCHAR2,
    p_msg_desc          IN  VARCHAR2,
    p_msg_params        IN  VARCHAR2,
    p_display_location  IN  VARCHAR2,
    p_related_url       IN  VARCHAR2,
    p_use_yn            IN  VARCHAR2,
    p_reg_user_id       IN  VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
) AS
    v_count     NUMBER;
    v_lang_code VARCHAR2(4);
BEGIN
    v_lang_code := NVL(p_lang_code, 'KO');

    -- 중복 체크 (MSG_CODE + LANG_CODE)
    SELECT COUNT(1) INTO v_count
    FROM TB_SYS_MESSAGE
    WHERE MSG_CODE = UPPER(p_msg_code)
      AND LANG_CODE = v_lang_code;

    IF v_count > 0 THEN
        p_result_code := -1; -- 중복
        p_result_msg := '이미 존재하는 메시지 코드입니다. (코드: ' || p_msg_code || ', 언어: ' || v_lang_code || ')';
        RETURN;
    END IF;

    -- 등록
    INSERT INTO TB_SYS_MESSAGE (
        MSG_CODE, LANG_CODE, MSG_TYPE, MSG_CATEGORY, MSG_TITLE,
        MSG_DESC, MSG_PARAMS, DISPLAY_LOCATION, RELATED_URL, USE_YN,
        REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        UPPER(p_msg_code),
        v_lang_code,
        p_msg_type,
        p_msg_category,
        p_msg_title,
        p_msg_desc,
        p_msg_params,
        p_display_location,
        p_related_url,
        NVL(p_use_yn, 'Y'),
        p_reg_user_id,
        SYSDATE,
        p_reg_user_id,
        SYSDATE
    );

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '메시지가 등록되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '메시지 등록 중 오류가 발생했습니다: ' || SQLERRM;
END SP_SYS_MESSAGE_INSERT;
/

-- =============================================================================
-- 4. SP_SYS_MESSAGE_UPDATE: 메시지 수정
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_SYS_MESSAGE_UPDATE(
    p_msg_code          IN  VARCHAR2,
    p_lang_code         IN  VARCHAR2,
    p_msg_type          IN  VARCHAR2,
    p_msg_category      IN  VARCHAR2,
    p_msg_title         IN  VARCHAR2,
    p_msg_desc          IN  VARCHAR2,
    p_msg_params        IN  VARCHAR2,
    p_display_location  IN  VARCHAR2,
    p_related_url       IN  VARCHAR2,
    p_use_yn            IN  VARCHAR2,
    p_upd_user_id       IN  VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
) AS
    v_count     NUMBER;
    v_lang_code VARCHAR2(4);
BEGIN
    v_lang_code := NVL(p_lang_code, 'KO');

    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_SYS_MESSAGE
    WHERE MSG_CODE = p_msg_code
      AND LANG_CODE = v_lang_code;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        p_result_msg := '메시지 정보를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 수정
    UPDATE TB_SYS_MESSAGE
    SET MSG_TYPE = NVL(p_msg_type, MSG_TYPE),
        MSG_CATEGORY = p_msg_category,
        MSG_TITLE = p_msg_title,
        MSG_DESC = NVL(p_msg_desc, MSG_DESC),
        MSG_PARAMS = p_msg_params,
        DISPLAY_LOCATION = p_display_location,
        RELATED_URL = p_related_url,
        USE_YN = NVL(p_use_yn, USE_YN),
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE MSG_CODE = p_msg_code
      AND LANG_CODE = v_lang_code;

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '메시지가 수정되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '메시지 수정 중 오류가 발생했습니다: ' || SQLERRM;
END SP_SYS_MESSAGE_UPDATE;
/

-- =============================================================================
-- 5. SP_SYS_MESSAGE_DELETE: 메시지 삭제 (물리 삭제)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_SYS_MESSAGE_DELETE(
    p_msg_code      IN  VARCHAR2,
    p_lang_code     IN  VARCHAR2,
    p_del_user_id   IN  VARCHAR2,
    p_result_code   OUT NUMBER,
    p_result_msg    OUT VARCHAR2
) AS
    v_count     NUMBER;
    v_lang_code VARCHAR2(4);
BEGIN
    v_lang_code := NVL(p_lang_code, 'KO');

    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_SYS_MESSAGE
    WHERE MSG_CODE = p_msg_code
      AND LANG_CODE = v_lang_code;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        p_result_msg := '메시지 정보를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 삭제
    DELETE FROM TB_SYS_MESSAGE
    WHERE MSG_CODE = p_msg_code
      AND LANG_CODE = v_lang_code;

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '메시지가 삭제되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '메시지 삭제 중 오류가 발생했습니다: ' || SQLERRM;
END SP_SYS_MESSAGE_DELETE;
/

-- =============================================================================
-- 권한 부여 (필요시)
-- =============================================================================
-- GRANT EXECUTE ON SP_SYS_MESSAGE_GET_LIST TO PUBLIC;
-- GRANT EXECUTE ON SP_SYS_MESSAGE_GET_DETAIL TO PUBLIC;
-- GRANT EXECUTE ON SP_SYS_MESSAGE_INSERT TO PUBLIC;
-- GRANT EXECUTE ON SP_SYS_MESSAGE_UPDATE TO PUBLIC;
-- GRANT EXECUTE ON SP_SYS_MESSAGE_DELETE TO PUBLIC;
