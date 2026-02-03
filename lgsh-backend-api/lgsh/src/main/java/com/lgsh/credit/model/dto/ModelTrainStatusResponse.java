package com.lgsh.credit.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 모델 학습 상태 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelTrainStatusResponse {

    private String modelId;             // 모델 ID
    private String modelNm;             // 모델명
    private String approvalStatus;      // 승인 상태
    private String approvalStatusNm;    // 승인 상태명

    private Integer progress;           // 진행률 (0~100)
    private String currentStep;         // 현재 진행 단계
    private List<TrainStep> steps;      // 단계별 상태

    private LocalDateTime trainingStartDt;  // 학습 시작일시
    private LocalDateTime estimatedEndDt;   // 예상 종료일시

    private String errorMessage;        // 에러 메시지 (실패 시)

    /**
     * 학습 단계
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrainStep {
        private String step;            // 단계명
        private String status;          // 상태 (COMPLETED/IN_PROGRESS/PENDING)
        private Integer duration;       // 소요시간 (초)
    }
}
