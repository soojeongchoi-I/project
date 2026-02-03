package com.lgsh.credit.batch.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 배치 실행 이력 VO
 * TB_BATCH_EXECUTION_HIST 테이블 전체 컬럼 매핑
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchExecutionHistVO {
    private Long batchSeq;           // 배치 SEQ (PK)
    private String batchId;          // 배치 ID
    private String batchType;        // 배치 유형 (RAW_DATA_LOAD, SCORE_CALC 등)
    private String dataClass;        // 데이터 분류
    private LocalDateTime startDt;   // 시작 일시
    private LocalDateTime endDt;     // 종료 일시
    private String status;           // 상태 (QUEUED/RUNNING/SUCCESS/FAILED/PARTIAL/CANCELED)
    private Integer totalCnt;        // 총 건수
    private Integer successCnt;      // 성공 건수
    private Integer failCnt;         // 실패 건수
    private String errorMessage;     // 에러 메시지
    private String execUserId;       // 실행자 ID
    private String regUserId;        // 등록자 ID
    private LocalDateTime regDt;     // 등록일시
    private String updUserId;        // 수정자 ID
    private LocalDateTime updDt;     // 수정일시
}
