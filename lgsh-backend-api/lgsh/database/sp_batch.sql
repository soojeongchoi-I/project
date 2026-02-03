-- =============================================================================
-- 배치관리 Stored Procedures
-- TB_BATCH_EXECUTION_HIST
-- =============================================================================

-- =============================================================================
-- 1. SP_BATCH_GET_HISTORY: 배치 실행 이력 목록 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_BATCH_GET_HISTORY(
    p_batch_type        IN  VARCHAR2,   -- 배치 유형
    p_status            IN  VARCHAR2,   -- 상태 (RUNNING/SUCCESS/FAILED)
    p_start_dt_from     IN  DATE,       -- 시작일시 시작
    p_start_dt_to       IN  DATE,       -- 시작일시 종료
    p_page              IN  NUMBER,
    p_size              IN  NUMBER,
    p_result            OUT SYS_REFCURSOR,
    p_total_count       OUT NUMBER
) AS
    v_offset    NUMBER;
BEGIN
    -- 페이징 offset 계산
    v_offset := p_page * p_size;

    -- 전체 건수 조회
    SELECT COUNT(1)
    INTO p_total_count
    FROM TB_BATCH_EXECUTION_HIST H
    WHERE (p_batch_type IS NULL OR H.BATCH_TYPE = p_batch_type)
      AND (p_status IS NULL OR H.STATUS = p_status)
      AND (p_start_dt_from IS NULL OR H.START_DT >= p_start_dt_from)
      AND (p_start_dt_to IS NULL OR H.START_DT < p_start_dt_to + 1);

    -- 목록 조회
    OPEN p_result FOR
        SELECT *
        FROM (
            SELECT
                H.BATCH_SEQ,
                H.BATCH_ID,
                H.BATCH_TYPE,
                H.DATA_CLASS,
                TO_CHAR(H.START_DT, 'YYYY-MM-DD HH24:MI:SS') AS START_DT,
                TO_CHAR(H.END_DT, 'YYYY-MM-DD HH24:MI:SS') AS END_DT,
                H.STATUS,
                H.TOTAL_CNT,
                H.SUCCESS_CNT,
                H.FAIL_CNT,
                H.ERROR_MESSAGE,
                H.EXEC_USER_ID,
                H.REG_USER_ID,
                TO_CHAR(H.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
                H.UPD_USER_ID,
                TO_CHAR(H.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT,
                ROW_NUMBER() OVER (ORDER BY H.START_DT DESC, H.BATCH_SEQ DESC) AS RN
            FROM TB_BATCH_EXECUTION_HIST H
            WHERE (p_batch_type IS NULL OR H.BATCH_TYPE = p_batch_type)
              AND (p_status IS NULL OR H.STATUS = p_status)
              AND (p_start_dt_from IS NULL OR H.START_DT >= p_start_dt_from)
              AND (p_start_dt_to IS NULL OR H.START_DT < p_start_dt_to + 1)
        )
        WHERE RN > v_offset AND RN <= v_offset + p_size;

EXCEPTION
    WHEN OTHERS THEN
        p_total_count := 0;
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_BATCH_GET_HISTORY;
/

-- =============================================================================
-- 2. SP_BATCH_GET_DETAIL: 배치 실행 이력 상세 조회
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_BATCH_GET_DETAIL(
    p_batch_seq     IN  NUMBER,
    p_result        OUT SYS_REFCURSOR,
    p_result_code   OUT NUMBER
) AS
    v_count     NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_BATCH_EXECUTION_HIST
    WHERE BATCH_SEQ = p_batch_seq;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
        RETURN;
    END IF;

    -- 상세 조회
    OPEN p_result FOR
        SELECT
            H.BATCH_SEQ,
            H.BATCH_ID,
            H.BATCH_TYPE,
            H.DATA_CLASS,
            TO_CHAR(H.START_DT, 'YYYY-MM-DD HH24:MI:SS') AS START_DT,
            TO_CHAR(H.END_DT, 'YYYY-MM-DD HH24:MI:SS') AS END_DT,
            H.STATUS,
            H.TOTAL_CNT,
            H.SUCCESS_CNT,
            H.FAIL_CNT,
            H.ERROR_MESSAGE,
            H.EXEC_USER_ID,
            H.REG_USER_ID,
            TO_CHAR(H.REG_DT, 'YYYY-MM-DD HH24:MI:SS') AS REG_DT,
            H.UPD_USER_ID,
            TO_CHAR(H.UPD_DT, 'YYYY-MM-DD HH24:MI:SS') AS UPD_DT
        FROM TB_BATCH_EXECUTION_HIST H
        WHERE H.BATCH_SEQ = p_batch_seq;

    p_result_code := 1; -- 성공

EXCEPTION
    WHEN OTHERS THEN
        p_result_code := 0; -- 실패
        OPEN p_result FOR SELECT NULL FROM DUAL WHERE 1=0;
END SP_BATCH_GET_DETAIL;
/

-- =============================================================================
-- 3. SP_BATCH_TRIGGER: 배치 수동 실행 (이력 생성)
-- 실제 배치 실행은 외부 Python 프로그램에서 수행하고,
-- 이 SP는 실행 이력만 생성합니다.
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_BATCH_TRIGGER(
    p_batch_type        IN  VARCHAR2,   -- 배치 유형
    p_data_class        IN  VARCHAR2,   -- 데이터 분류 (선택)
    p_exec_user_id      IN  VARCHAR2,   -- 실행자 ID
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2,
    p_batch_seq         OUT NUMBER      -- 생성된 배치 SEQ 반환
) AS
    v_batch_id      VARCHAR2(30);
    v_new_seq       NUMBER;
BEGIN
    -- 배치 ID 생성 (BATCH_YYYYMMDDHHMMSS)
    v_batch_id := 'BATCH_' || TO_CHAR(SYSDATE, 'YYYYMMDDHH24MISS');

    -- 새로운 시퀀스 값 조회 (BATCH_SEQ는 수동 채번)
    SELECT NVL(MAX(BATCH_SEQ), 0) + 1 INTO v_new_seq
    FROM TB_BATCH_EXECUTION_HIST;

    -- 배치 실행 이력 생성 (상태: QUEUED - 대기중)
    INSERT INTO TB_BATCH_EXECUTION_HIST (
        BATCH_SEQ, BATCH_ID, BATCH_TYPE, DATA_CLASS,
        START_DT, END_DT, STATUS,
        TOTAL_CNT, SUCCESS_CNT, FAIL_CNT, ERROR_MESSAGE,
        EXEC_USER_ID, REG_USER_ID, REG_DT, UPD_USER_ID, UPD_DT
    ) VALUES (
        v_new_seq,
        v_batch_id,
        p_batch_type,
        p_data_class,
        SYSDATE,  -- 시작 시간
        NULL,     -- 종료 시간 (미정)
        'QUEUED', -- 상태: 대기중 (외부 프로세스에서 RUNNING -> SUCCESS/FAILED 변경)
        0,        -- 총 건수
        0,        -- 성공 건수
        0,        -- 실패 건수
        NULL,     -- 에러 메시지
        p_exec_user_id,
        p_exec_user_id,
        SYSDATE,
        p_exec_user_id,
        SYSDATE
    );

    COMMIT;

    p_batch_seq := v_new_seq;
    p_result_code := 1; -- 성공
    p_result_msg := '배치 실행 요청이 등록되었습니다. (배치 ID: ' || v_batch_id || ')';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_batch_seq := NULL;
        p_result_code := 0; -- 실패
        p_result_msg := '배치 실행 등록 중 오류가 발생했습니다: ' || SQLERRM;
END SP_BATCH_TRIGGER;
/

-- =============================================================================
-- 4. SP_BATCH_UPDATE_STATUS: 배치 상태 업데이트 (Python 배치에서 호출)
-- =============================================================================
CREATE OR REPLACE PROCEDURE SP_BATCH_UPDATE_STATUS(
    p_batch_seq         IN  NUMBER,
    p_status            IN  VARCHAR2,   -- RUNNING/SUCCESS/FAILED/PARTIAL/CANCELED
    p_total_cnt         IN  NUMBER,
    p_success_cnt       IN  NUMBER,
    p_fail_cnt          IN  NUMBER,
    p_error_message     IN  CLOB,
    p_upd_user_id       IN  VARCHAR2,
    p_result_code       OUT NUMBER,
    p_result_msg        OUT VARCHAR2
) AS
    v_count     NUMBER;
BEGIN
    -- 존재 체크
    SELECT COUNT(1) INTO v_count
    FROM TB_BATCH_EXECUTION_HIST
    WHERE BATCH_SEQ = p_batch_seq;

    IF v_count = 0 THEN
        p_result_code := -2; -- 존재하지 않음
        p_result_msg := '배치 이력을 찾을 수 없습니다.';
        RETURN;
    END IF;

    -- 상태 업데이트
    UPDATE TB_BATCH_EXECUTION_HIST
    SET STATUS = p_status,
        END_DT = CASE WHEN p_status IN ('SUCCESS', 'FAILED', 'PARTIAL', 'CANCELED') THEN SYSDATE ELSE END_DT END,
        TOTAL_CNT = NVL(p_total_cnt, TOTAL_CNT),
        SUCCESS_CNT = NVL(p_success_cnt, SUCCESS_CNT),
        FAIL_CNT = NVL(p_fail_cnt, FAIL_CNT),
        ERROR_MESSAGE = p_error_message,
        UPD_USER_ID = p_upd_user_id,
        UPD_DT = SYSDATE
    WHERE BATCH_SEQ = p_batch_seq;

    COMMIT;
    p_result_code := 1; -- 성공
    p_result_msg := '배치 상태가 업데이트되었습니다.';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_result_code := 0; -- 실패
        p_result_msg := '배치 상태 업데이트 중 오류가 발생했습니다: ' || SQLERRM;
END SP_BATCH_UPDATE_STATUS;
/

-- =============================================================================
-- 권한 부여 (필요시)
-- =============================================================================
-- GRANT EXECUTE ON SP_BATCH_GET_HISTORY TO PUBLIC;
-- GRANT EXECUTE ON SP_BATCH_GET_DETAIL TO PUBLIC;
-- GRANT EXECUTE ON SP_BATCH_TRIGGER TO PUBLIC;
-- GRANT EXECUTE ON SP_BATCH_UPDATE_STATUS TO PUBLIC;
