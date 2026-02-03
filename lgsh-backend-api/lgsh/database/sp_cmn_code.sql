-- =============================================================================
-- 공통코드 관리 Stored Procedures
-- TB_CMN_CODE_MAJOR (대분류), TB_CMN_CODE_MINOR (소분류)
-- =============================================================================

-- =============================================================================
-- 1. SP_CMN_CODE_MAJOR_LIST: 대분류 코드 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MAJOR_LIST(
    p_major_code     IN  VARCHAR2,
    p_major_code_nm  IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_page           IN  NUMBER,
    p_size           IN  NUMBER,
    p_result         OUT SYS_REFCURSOR,
    p_total_count    OUT NUMBER
) AS
    v_offset NUMBER;
BEGIN
    -- 페이징 offset 계산
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(1)
    INTO p_total_count
    FROM TB_CMN_CODE_MAJOR M
    WHERE (p_major_code IS NULL OR UPPER(M.MAJOR_CODE) LIKE '%' || UPPER(p_major_code) || '%')
      AND (p_major_code_nm IS NULL OR UPPER(M.MAJOR_CODE_NM) LIKE '%' || UPPER(p_major_code_nm) || '%')
      AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn);

    -- 목록 조회
    OPEN p_result FOR
        SELECT *
        FROM (
            SELECT
                M.MAJOR_CODE,
                M.MAJOR_CODE_NM,
                M.MAJOR_CODE_DESC,
                M.SYS_YN,
                M.USE_YN,
                M.SORT_ORDER,
                NVL((SELECT COUNT(1) FROM TB_CMN_CODE_MINOR WHERE MAJOR_CODE = M.MAJOR_CODE), 0) AS CHILD_CNT,
                M.REG_USER_ID,
                M.REG_DT,
                M.UPD_USER_ID,
                M.UPD_DT,
                ROW_NUMBER() OVER (ORDER BY M.SORT_ORDER, M.MAJOR_CODE) AS RN
            FROM TB_CMN_CODE_MAJOR M
            WHERE (p_major_code IS NULL OR UPPER(M.MAJOR_CODE) LIKE '%' || UPPER(p_major_code) || '%')
              AND (p_major_code_nm IS NULL OR UPPER(M.MAJOR_CODE_NM) LIKE '%' || UPPER(p_major_code_nm) || '%')
              AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn)
        )
        WHERE RN > v_offset AND RN <= v_offset + p_size;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_CMN_CODE_MAJOR_LIST;
/

-- =============================================================================
-- 2. SP_CMN_CODE_MAJOR_INSERT: 대분류 코드 등록
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MAJOR_INSERT(
    p_major_code     IN  VARCHAR2,
    p_major_code_nm  IN  VARCHAR2,
    p_major_code_desc IN VARCHAR2,
    p_sys_yn         IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_sort_order     IN  NUMBER,
    p_reg_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
BEGIN
    -- 중복 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_CMN_CODE_MAJOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    IF v_count > 0 THEN
        p_result := -1; -- 중복
        RETURN;
    END IF;

    -- 등록
    INSERT INTO TB_CMN_CODE_MAJOR (
        MAJOR_CODE, MAJOR_CODE_NM, MAJOR_CODE_DESC,
        SYS_YN, USE_YN, SORT_ORDER,
        REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        UPPER(p_major_code), p_major_code_nm, p_major_code_desc,
        NVL(p_sys_yn, 'N'), NVL(p_use_yn, 'Y'), NVL(p_sort_order, 0),
        p_reg_user_id, SYSDATE, p_reg_user_id, SYSDATE
    );

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MAJOR_INSERT;
/

-- =============================================================================
-- 3. SP_CMN_CODE_MAJOR_UPDATE: 대분류 코드 수정
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MAJOR_UPDATE(
    p_major_code     IN  VARCHAR2,
    p_major_code_nm  IN  VARCHAR2,
    p_major_code_desc IN VARCHAR2,
    p_sys_yn         IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_sort_order     IN  NUMBER,
    p_upd_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
    v_sys_yn VARCHAR2(1);
BEGIN
    -- 존재 체크
    SELECT COUNT(1), MAX(SYS_YN) INTO v_count, v_sys_yn
    FROM TB_CMN_CODE_MAJOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    IF v_count = 0 THEN
        p_result := -2; -- 존재하지 않음
        RETURN;
    END IF;

    -- 시스템 코드인 경우 SYS_YN, USE_YN 변경 불가
    IF v_sys_yn = 'Y' AND (p_sys_yn = 'N' OR p_use_yn = 'N') THEN
        p_result := -3; -- 시스템코드 수정 불가
        RETURN;
    END IF;

    -- 수정
    UPDATE TB_CMN_CODE_MAJOR
    SET MAJOR_CODE_NM = NVL(p_major_code_nm, MAJOR_CODE_NM),
        MAJOR_CODE_DESC = p_major_code_desc,
        SYS_YN = CASE WHEN v_sys_yn = 'Y' THEN 'Y' ELSE NVL(p_sys_yn, SYS_YN) END,
        USE_YN = CASE WHEN v_sys_yn = 'Y' THEN 'Y' ELSE NVL(p_use_yn, USE_YN) END,
        SORT_ORDER = NVL(p_sort_order, SORT_ORDER),
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MAJOR_UPDATE;
/

-- =============================================================================
-- 4. SP_CMN_CODE_MAJOR_DELETE: 대분류 코드 삭제
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MAJOR_DELETE(
    p_major_code     IN  VARCHAR2,
    p_upd_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
    v_sys_yn VARCHAR2(1);
    v_minor_count NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1), MAX(SYS_YN) INTO v_count, v_sys_yn
    FROM TB_CMN_CODE_MAJOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    IF v_count = 0 THEN
        p_result := -2; -- 존재하지 않음
        RETURN;
    END IF;

    -- 시스템 코드 체크
    IF v_sys_yn = 'Y' THEN
        p_result := -3; -- 시스템코드 삭제 불가
        RETURN;
    END IF;

    -- 하위 소분류 코드 존재 체크
    SELECT COUNT(1) INTO v_minor_count
    FROM TB_CMN_CODE_MINOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    IF v_minor_count > 0 THEN
        p_result := -4; -- 하위코드 존재
        RETURN;
    END IF;

    -- 물리 삭제
    DELETE FROM TB_CMN_CODE_MAJOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MAJOR_DELETE;
/

-- =============================================================================
-- 5. SP_CMN_CODE_MINOR_LIST: 소분류 코드 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MINOR_LIST(
    p_major_code     IN  VARCHAR2,
    p_minor_code     IN  VARCHAR2,
    p_minor_code_nm  IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_page           IN  NUMBER,
    p_size           IN  NUMBER,
    p_result         OUT SYS_REFCURSOR,
    p_total_count    OUT NUMBER
) AS
    v_offset NUMBER;
BEGIN
    -- 페이징 offset 계산
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(1)
    INTO p_total_count
    FROM TB_CMN_CODE_MINOR M
    WHERE (p_major_code IS NULL OR UPPER(M.MAJOR_CODE) = UPPER(p_major_code))
      AND (p_minor_code IS NULL OR UPPER(M.MINOR_CODE) LIKE '%' || UPPER(p_minor_code) || '%')
      AND (p_minor_code_nm IS NULL OR UPPER(M.MINOR_CODE_NM) LIKE '%' || UPPER(p_minor_code_nm) || '%')
      AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn);

    -- 목록 조회
    OPEN p_result FOR
        SELECT *
        FROM (
            SELECT
                M.MAJOR_CODE,
                M.MINOR_CODE,
                M.MINOR_CODE_NM,
                M.MINOR_CODE_DESC,
                M.CODE_VALUE,
                M.SYS_YN,
                M.USE_YN,
                M.SORT_ORDER,
                M.ATTR1,
                M.ATTR2,
                M.ATTR3,
                M.REG_USER_ID,
                M.REG_DT,
                M.UPD_USER_ID,
                M.UPD_DT,
                ROW_NUMBER() OVER (ORDER BY M.SORT_ORDER, M.MINOR_CODE) AS RN
            FROM TB_CMN_CODE_MINOR M
            WHERE (p_major_code IS NULL OR UPPER(M.MAJOR_CODE) = UPPER(p_major_code))
              AND (p_minor_code IS NULL OR UPPER(M.MINOR_CODE) LIKE '%' || UPPER(p_minor_code) || '%')
              AND (p_minor_code_nm IS NULL OR UPPER(M.MINOR_CODE_NM) LIKE '%' || UPPER(p_minor_code_nm) || '%')
              AND (p_use_yn IS NULL OR M.USE_YN = p_use_yn)
        )
        WHERE RN > v_offset AND RN <= v_offset + p_size;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_CMN_CODE_MINOR_LIST;
/

-- =============================================================================
-- 6. SP_CMN_CODE_MINOR_INSERT: 소분류 코드 등록
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MINOR_INSERT(
    p_major_code     IN  VARCHAR2,
    p_minor_code     IN  VARCHAR2,
    p_minor_code_nm  IN  VARCHAR2,
    p_minor_code_desc IN VARCHAR2,
    p_code_value     IN  VARCHAR2,
    p_sys_yn         IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_sort_order     IN  NUMBER,
    p_attr1          IN  VARCHAR2,
    p_attr2          IN  VARCHAR2,
    p_attr3          IN  VARCHAR2,
    p_reg_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
    v_major_count NUMBER;
BEGIN
    -- 대분류 코드 존재 체크
    SELECT COUNT(1) INTO v_major_count
    FROM TB_CMN_CODE_MAJOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code);

    IF v_major_count = 0 THEN
        p_result := -5; -- 대분류코드 없음
        RETURN;
    END IF;

    -- 중복 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_CMN_CODE_MINOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code)
      AND UPPER(MINOR_CODE) = UPPER(p_minor_code);

    IF v_count > 0 THEN
        p_result := -1; -- 중복
        RETURN;
    END IF;

    -- 등록
    INSERT INTO TB_CMN_CODE_MINOR (
        MAJOR_CODE, MINOR_CODE, MINOR_CODE_NM, MINOR_CODE_DESC, CODE_VALUE,
        SYS_YN, USE_YN, SORT_ORDER, ATTR1, ATTR2, ATTR3,
        REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        UPPER(p_major_code), UPPER(p_minor_code), p_minor_code_nm, p_minor_code_desc, p_code_value,
        NVL(p_sys_yn, 'N'), NVL(p_use_yn, 'Y'), NVL(p_sort_order, 0), p_attr1, p_attr2, p_attr3,
        p_reg_user_id, SYSDATE, p_reg_user_id, SYSDATE
    );

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MINOR_INSERT;
/

-- =============================================================================
-- 7. SP_CMN_CODE_MINOR_UPDATE: 소분류 코드 수정
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MINOR_UPDATE(
    p_major_code     IN  VARCHAR2,
    p_minor_code     IN  VARCHAR2,
    p_minor_code_nm  IN  VARCHAR2,
    p_minor_code_desc IN VARCHAR2,
    p_code_value     IN  VARCHAR2,
    p_sys_yn         IN  VARCHAR2,
    p_use_yn         IN  VARCHAR2,
    p_sort_order     IN  NUMBER,
    p_attr1          IN  VARCHAR2,
    p_attr2          IN  VARCHAR2,
    p_attr3          IN  VARCHAR2,
    p_upd_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
    v_sys_yn VARCHAR2(1);
BEGIN
    -- 존재 체크
    SELECT COUNT(1), MAX(SYS_YN) INTO v_count, v_sys_yn
    FROM TB_CMN_CODE_MINOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code)
      AND UPPER(MINOR_CODE) = UPPER(p_minor_code);

    IF v_count = 0 THEN
        p_result := -2; -- 존재하지 않음
        RETURN;
    END IF;

    -- 시스템 코드인 경우 SYS_YN, USE_YN 변경 불가
    IF v_sys_yn = 'Y' AND (p_sys_yn = 'N' OR p_use_yn = 'N') THEN
        p_result := -3; -- 시스템코드 수정 불가
        RETURN;
    END IF;

    -- 수정
    UPDATE TB_CMN_CODE_MINOR
    SET MINOR_CODE_NM = NVL(p_minor_code_nm, MINOR_CODE_NM),
        MINOR_CODE_DESC = p_minor_code_desc,
        CODE_VALUE = p_code_value,
        SYS_YN = CASE WHEN v_sys_yn = 'Y' THEN 'Y' ELSE NVL(p_sys_yn, SYS_YN) END,
        USE_YN = CASE WHEN v_sys_yn = 'Y' THEN 'Y' ELSE NVL(p_use_yn, USE_YN) END,
        SORT_ORDER = NVL(p_sort_order, SORT_ORDER),
        ATTR1 = p_attr1,
        ATTR2 = p_attr2,
        ATTR3 = p_attr3,
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code)
      AND UPPER(MINOR_CODE) = UPPER(p_minor_code);

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MINOR_UPDATE;
/

-- =============================================================================
-- 8. SP_CMN_CODE_MINOR_DELETE: 소분류 코드 삭제
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_CMN_CODE_MINOR_DELETE(
    p_major_code     IN  VARCHAR2,
    p_minor_code     IN  VARCHAR2,
    p_upd_user_id    IN  VARCHAR2,
    p_result         OUT NUMBER
) AS
    v_count NUMBER;
    v_sys_yn VARCHAR2(1);
BEGIN
    -- 존재 체크
    SELECT COUNT(1), MAX(SYS_YN) INTO v_count, v_sys_yn
    FROM TB_CMN_CODE_MINOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code)
      AND UPPER(MINOR_CODE) = UPPER(p_minor_code);

    IF v_count = 0 THEN
        p_result := -2; -- 존재하지 않음
        RETURN;
    END IF;

    -- 시스템 코드 체크
    IF v_sys_yn = 'Y' THEN
        p_result := -3; -- 시스템코드 삭제 불가
        RETURN;
    END IF;

    -- 물리 삭제
    DELETE FROM TB_CMN_CODE_MINOR
    WHERE UPPER(MAJOR_CODE) = UPPER(p_major_code)
      AND UPPER(MINOR_CODE) = UPPER(p_minor_code);

    COMMIT;
    p_result := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result := 0; -- 실패
END SP_CMN_CODE_MINOR_DELETE;
/
