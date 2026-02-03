-- =============================================================================
-- SP_DELETE_USER 수정 - 반려 시 USE_YN = 'R' 처리
-- 작성일: 2026-01-28
-- 설명: 미승인 사용자 반려 시 'R'(Rejected)로 처리하여 승인대기와 구분
-- =============================================================================

CREATE OR REPLACE PROCEDURE SP_DELETE_USER(
    P_USER_ID       IN VARCHAR2,
    P_DEL_USER_ID   IN VARCHAR2,
    P_RESULT_CODE   OUT NUMBER,
    P_RESULT_MSG    OUT VARCHAR2
)
IS
    V_EXISTS NUMBER;
    V_USE_YN VARCHAR2(1);
BEGIN
    -- 사용자 존재 여부 확인
    SELECT COUNT(*), MAX(USE_YN)
    INTO V_EXISTS, V_USE_YN
    FROM TB_USER
    WHERE USER_ID = P_USER_ID;

    IF V_EXISTS = 0 THEN
        P_RESULT_CODE := -1;
        P_RESULT_MSG := '사용자를 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 미승인(N) 사용자는 반려(R) 처리, 승인된 사용자는 비활성화(N) 처리
    IF V_USE_YN = 'N' THEN
        -- 반려 처리
        UPDATE TB_USER
        SET USE_YN = 'R',
            UPD_USER_ID = P_DEL_USER_ID,
            UPD_DT = SYSDATE
        WHERE USER_ID = P_USER_ID;
    ELSE
        -- 승인된 사용자 비활성화
        UPDATE TB_USER
        SET USE_YN = 'N',
            UPD_USER_ID = P_DEL_USER_ID,
            UPD_DT = SYSDATE
        WHERE USER_ID = P_USER_ID;
    END IF;

    COMMIT;
    P_RESULT_CODE := 0;
    P_RESULT_MSG := '처리 성공';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        P_RESULT_CODE := -99;
        P_RESULT_MSG := SQLERRM;
END SP_DELETE_USER;
/

-- =============================================================================
-- 완료 메시지
-- =============================================================================
SELECT 'SP_DELETE_USER 수정 완료 - 반려 시 USE_YN=R 처리' AS RESULT FROM DUAL;
