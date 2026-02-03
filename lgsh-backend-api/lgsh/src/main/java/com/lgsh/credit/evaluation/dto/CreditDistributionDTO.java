package com.lgsh.credit.evaluation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class CreditDistributionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditDistributionStats {
        private Integer average;
        private Integer median;
        private Integer max;
        private Integer min;
        private Integer stddev;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditDistributionResponse {
        private Map<String, Integer> gradeCounts;
        private CreditDistributionStats stats;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditDistributionServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditDistributionResponse data;
    }
}
