package com.lgsh.credit.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 모델 학습 요청 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelTrainRequest {

    @NotBlank(message = "모델 ID는 필수입니다")
    private String modelId;             // 모델 ID

    private TrainingConfig trainingConfig;  // 학습 설정

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrainingConfig {
        @Builder.Default
        private BigDecimal testSize = new BigDecimal("0.2");     // 테스트 데이터 비율
        @Builder.Default
        private Integer randomState = 42;                         // 랜덤 시드
        @Builder.Default
        private Integer crossValidation = 5;                      // K-Fold 교차검증
    }
}
