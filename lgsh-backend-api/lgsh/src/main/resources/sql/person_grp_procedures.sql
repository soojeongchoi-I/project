-- ======================================================================
-- 관리그룹(TB_PERSON_GRP) Stored Procedures
-- 작성일: 2026-01-20
-- ======================================================================

-- 1. SP_SELECT_PERSON_GRP_LIST: 관리그룹 목록 조회
CREATE OR REPLACE PROCEDURE SP_SELECT_PERSON_GRP_LIST(
    P_COMPANY_ID    IN  VARCHAR2,
    P_USER_ID       IN  VARCHAR2 DEFAULT NULL,
    P_USE_YN        IN  CHAR DEFAULT 'Y',
    P_RESULT        OUT SYS_REFCURSOR
)
AS
BEGIN
    OPEN P_RESULT FOR
        SELECT
            PERSON_GRP,
            USER_ID,
            COMPANY_ID,
            PERSON_GRP_NM,
            PERSON_NM_ENG,
            USE_YN,
            REG_USER_ID,
            REG_DT,
            UPD_USER_ID,
            UPD_DT
        FROM TB_PERSON_GRP
        WHERE (P_COMPANY_ID IS NULL OR COMPANY_ID = P_COMPANY_ID)
          AND (P_USER_ID IS NULL OR USER_ID = P_USER_ID)
          AND (P_USE_YN IS NULL OR USE_YN = P_USE_YN)
        ORDER BY REG_DT DESC;
END SP_SELECT_PERSON_GRP_LIST;
/

-- 2. SP_SELECT_PERSON_GRP: 관리그룹 단건 조회
CREATE OR REPLACE PROCEDURE SP_SELECT_PERSON_GRP(
    P_PERSON_GRP IN  VARCHAR2,
    P_USER_ID    IN  VARCHAR2,
    P_RESULT     OUT SYS_REFCURSOR
)
AS
BEGIN
    OPEN P_RESULT FOR
        SELECT
            PERSON_GRP,
            USER_ID,
            COMPANY_ID,
            PERSON_GRP_NM,
            PERSON_NM_ENG,
            USE_YN,
            REG_USER_ID,
            REG_DT,
            UPD_USER_ID,
            UPD_DT
        FROM TB_PERSON_GRP
        WHERE PERSON_GRP = P_PERSON_GRP
          AND USER_ID = P_USER_ID
          AND USE_YN = 'Y';
END SP_SELECT_PERSON_GRP;
/

-- 3. SP_INSERT_PERSON_GRP: 관리그룹 등록
CREATE OR REPLACE PROCEDURE SP_INSERT_PERSON_GRP(
    P_PERSON_GRP    IN VARCHAR2,
    P_USER_ID       IN VARCHAR2,
    P_COMPANY_ID    IN VARCHAR2,
    P_PERSON_GRP_NM IN VARCHAR2,
    P_PERSON_NM_ENG IN VARCHAR2,
    P_REG_USER_ID   IN VARCHAR2,
    P_RESULT        OUT NUMBER  -- 1: 성공, 0: 실패, -1: 중복
)
AS
    V_COUNT NUMBER;
BEGIN
    -- 중복 체크
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_PERSON_GRP
    WHERE PERSON_GRP = P_PERSON_GRP
      AND USER_ID = P_USER_ID;

    IF V_COUNT > 0 THEN
        P_RESULT := -1;  -- 중복
        RETURN;
    END IF;

    INSERT INTO TB_PERSON_GRP (
        PERSON_GRP, USER_ID, COMPANY_ID, PERSON_GRP_NM, PERSON_NM_ENG,
        USE_YN, REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        P_PERSON_GRP, P_USER_ID, P_COMPANY_ID, P_PERSON_GRP_NM, P_PERSON_NM_ENG,
        'Y', P_REG_USER_ID, SYSDATE, P_REG_USER_ID, SYSDATE
    );

    P_RESULT := 1;  -- 성공
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        P_RESULT := 0;  -- 실패
        ROLLBACK;
END SP_INSERT_PERSON_GRP;
/

-- 4. SP_UPDATE_PERSON_GRP: 관리그룹 수정
CREATE OR REPLACE PROCEDURE SP_UPDATE_PERSON_GRP(
    P_PERSON_GRP    IN VARCHAR2,
    P_USER_ID       IN VARCHAR2,
    P_PERSON_GRP_NM IN VARCHAR2,
    P_PERSON_NM_ENG IN VARCHAR2,
    P_USE_YN        IN CHAR,
    P_UPD_USER_ID   IN VARCHAR2,
    P_RESULT        OUT NUMBER  -- 1: 성공, 0: 실패, -2: 존재하지 않음
)
AS
    V_COUNT NUMBER;
BEGIN
    -- 존재 여부 확인
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_PERSON_GRP
    WHERE PERSON_GRP = P_PERSON_GRP
      AND USER_ID = P_USER_ID;

    IF V_COUNT = 0 THEN
        P_RESULT := -2;  -- 존재하지 않음
        RETURN;
    END IF;

    UPDATE TB_PERSON_GRP
    SET PERSON_GRP_NM = P_PERSON_GRP_NM,
        PERSON_NM_ENG = P_PERSON_NM_ENG,
        USE_YN = P_USE_YN,
        UPD_USER_ID = P_UPD_USER_ID,
        UPD_DT = SYSDATE
    WHERE PERSON_GRP = P_PERSON_GRP
      AND USER_ID = P_USER_ID;

    P_RESULT := 1;  -- 성공
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        P_RESULT := 0;  -- 실패
        ROLLBACK;
END SP_UPDATE_PERSON_GRP;
/

-- 5. SP_DELETE_PERSON_GRP: 관리그룹 삭제 (논리삭제)
CREATE OR REPLACE PROCEDURE SP_DELETE_PERSON_GRP(
    P_PERSON_GRP  IN VARCHAR2,
    P_USER_ID     IN VARCHAR2,
    P_UPD_USER_ID IN VARCHAR2,
    P_RESULT      OUT NUMBER  -- 1: 성공, 0: 실패, -2: 존재하지 않음
)
AS
    V_COUNT NUMBER;
BEGIN
    -- 존재 여부 확인
    SELECT COUNT(*) INTO V_COUNT
    FROM TB_PERSON_GRP
    WHERE PERSON_GRP = P_PERSON_GRP
      AND USER_ID = P_USER_ID
      AND USE_YN = 'Y';

    IF V_COUNT = 0 THEN
        P_RESULT := -2;
        RETURN;
    END IF;

    -- 논리삭제 (USE_YN = 'N')
    UPDATE TB_PERSON_GRP
    SET USE_YN = 'N',
        UPD_USER_ID = P_UPD_USER_ID,
        UPD_DT = SYSDATE
    WHERE PERSON_GRP = P_PERSON_GRP
      AND USER_ID = P_USER_ID;

    P_RESULT := 1;
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        P_RESULT := 0;
        ROLLBACK;
END SP_DELETE_PERSON_GRP;
/

-- 6. SP_BATCH_INSERT_PERSON_GRP: 관리그룹 배치 등록
CREATE OR REPLACE PROCEDURE SP_BATCH_INSERT_PERSON_GRP(
    P_DATA_XML    IN CLOB,  -- XML 형태로 전달
    P_SUCCESS_CNT OUT NUMBER,
    P_FAIL_CNT    OUT NUMBER
)
AS
    V_RESULT NUMBER;
BEGIN
    P_SUCCESS_CNT := 0;
    P_FAIL_CNT := 0;

    FOR rec IN (
        SELECT
            EXTRACTVALUE(VALUE(t), '/item/personGrp') AS PERSON_GRP,
            EXTRACTVALUE(VALUE(t), '/item/userId') AS USER_ID,
            EXTRACTVALUE(VALUE(t), '/item/companyId') AS COMPANY_ID,
            EXTRACTVALUE(VALUE(t), '/item/personGrpNm') AS PERSON_GRP_NM,
            EXTRACTVALUE(VALUE(t), '/item/personNmEng') AS PERSON_NM_ENG,
            EXTRACTVALUE(VALUE(t), '/item/regUserId') AS REG_USER_ID
        FROM TABLE(XMLSEQUENCE(XMLTYPE(P_DATA_XML).EXTRACT('/items/item'))) t
    ) LOOP
        BEGIN
            SP_INSERT_PERSON_GRP(
                rec.PERSON_GRP,
                rec.USER_ID,
                rec.COMPANY_ID,
                rec.PERSON_GRP_NM,
                rec.PERSON_NM_ENG,
                rec.REG_USER_ID,
                V_RESULT
            );

            IF V_RESULT = 1 THEN
                P_SUCCESS_CNT := P_SUCCESS_CNT + 1;
            ELSE
                P_FAIL_CNT := P_FAIL_CNT + 1;
            END IF;
        EXCEPTION
            WHEN OTHERS THEN
                P_FAIL_CNT := P_FAIL_CNT + 1;
        END;
    END LOOP;

    COMMIT;
END SP_BATCH_INSERT_PERSON_GRP;
/

-- SP 생성 확인 쿼리
SELECT OBJECT_NAME, OBJECT_TYPE, STATUS
FROM USER_OBJECTS
WHERE OBJECT_NAME LIKE 'SP_%PERSON_GRP%'
ORDER BY OBJECT_NAME;
