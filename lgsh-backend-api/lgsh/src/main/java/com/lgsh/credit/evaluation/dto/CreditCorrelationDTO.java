package com.lgsh.credit.evaluation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class CreditCorrelationDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditCorrelationPair {
        private String var1;
        private String var2;
        private Double corrCoef;
        private Double stability;
        private Integer sampleCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditCorrelationResponse {
        private String modelId;
        private List<String> variables;
        private List<List<Double>> correlationMatrix;
        private List<List<Double>> stabilityMatrix;
        private List<CreditCorrelationPair> pairs;
        private Integer sampleCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditCorrelationServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditCorrelationResponse data;
    }
}
