package com.lgsh.credit.evaluation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class CreditRunDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditRunRequest {
        @NotBlank(message = "대상자 ID는 필수입니다.")
        @Size(max = 20, message = "대상자 ID는 20자 이하여야 합니다.")
        private String personId;

        @NotBlank(message = "모델 ID는 필수입니다.")
        @Size(max = 20, message = "모델 ID는 20자 이하여야 합니다.")
        private String modelId;

        @NotBlank(message = "배치 설명은 필수입니다.")
        @Size(max = 200, message = "배치 설명은 200자 이하여야 합니다.")
        private String batchDesc;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditRunResponse {
        private String evalId;
        private Integer creditScore;
        private String creditGrade;
        private Map<String, Integer> itemScores;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditRunServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditRunResponse data;
    }
}
