package com.lgsh.credit.batch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 배치 실행 이력 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchHistoryResponse {

    private Long batchSeq;           // 배치 SEQ
    private String batchId;          // 배치 ID
    private String batchType;        // 배치 유형
    private String batchTypeName;    // 배치 유형명 (조인 조회시)
    private String dataClass;        // 데이터 분류
    private String startDt;          // 시작 일시
    private String endDt;            // 종료 일시
    private String status;           // 상태
    private String statusName;       // 상태명 (조인 조회시)
    private Integer totalCnt;        // 총 건수
    private Integer successCnt;      // 성공 건수
    private Integer failCnt;         // 실패 건수
    private String errorMessage;     // 에러 메시지
    private String execUserId;       // 실행자 ID
    private String regUserId;        // 등록자 ID
    private String regDt;            // 등록일시
    private String updUserId;        // 수정자 ID
    private String updDt;            // 수정일시
}
