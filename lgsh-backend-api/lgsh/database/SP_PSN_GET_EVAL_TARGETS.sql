CREATE OR REPLACE PROCEDURE SP_PSN_GET_EVAL_TARGETS
(
    p_company_id   IN VARCHAR2,
    p_person_nm    IN VARCHAR2,
    p_person_grp   IN VARCHAR2,
    p_use_yn       IN CHAR,
    p_page         IN NUMBER,  -- 1-based page index
    p_size         IN NUMBER,  -- Page size
    o_cursor       OUT SYS_REFCURSOR,
    o_total_count  OUT NUMBER
)
IS
    v_offset NUMBER;
BEGIN
    v_offset := (p_page - 1) * p_size;

    SELECT COUNT(*)
    INTO o_total_count
    FROM TB_PERSON A
    WHERE (p_company_id IS NULL OR A.COMPANY_ID = p_company_id)
      AND (p_person_nm IS NULL OR A.PERSON_NM LIKE '%' || p_person_nm || '%')
      AND (p_person_grp IS NULL OR A.PERSON_GRP = p_person_grp)
      AND (p_use_yn IS NULL OR A.USE_YN = p_use_yn);

    OPEN o_cursor FOR
    SELECT
        A.PERSON_ID,
        A.PERSON_NO,
        A.PERSON_NM,
        A.MOBILE_NO,
        A.PERSON_GRP,
        G.PERSON_GRP_NM,
        A.USE_YN,
        S.CREDIT_SCORE AS RECENT_SCORE,
        TO_CHAR(S.SCORE_DT, 'YYYY-MM-DD') AS RECENT_SCORE_DT
    FROM TB_PERSON A
    LEFT JOIN TB_PERSON_GRP G
        ON A.PERSON_GRP = G.PERSON_GRP
    LEFT JOIN (
        SELECT
            PERSON_ID,
            CREDIT_SCORE,
            SCORE_DT,
            ROW_NUMBER() OVER (PARTITION BY PERSON_ID ORDER BY SCORE_DT DESC) AS RN
        FROM TB_CREDIT_SCORE_HIST
    ) S
        ON A.PERSON_ID = S.PERSON_ID
       AND S.RN = 1
    WHERE (p_company_id IS NULL OR A.COMPANY_ID = p_company_id)
      AND (p_person_nm IS NULL OR A.PERSON_NM LIKE '%' || p_person_nm || '%')
      AND (p_person_grp IS NULL OR A.PERSON_GRP = p_person_grp)
      AND (p_use_yn IS NULL OR A.USE_YN = p_use_yn)
    ORDER BY A.REG_DT DESC
    OFFSET v_offset ROWS FETCH NEXT p_size ROWS ONLY;
END SP_PSN_GET_EVAL_TARGETS;
/
