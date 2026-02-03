package com.lgsh.credit.batch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 배치 수동 실행 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchTriggerResponse {

    private Long batchSeq;           // 생성된 배치 SEQ
    private String batchId;          // 생성된 배치 ID
    private String message;          // 결과 메시지
}
