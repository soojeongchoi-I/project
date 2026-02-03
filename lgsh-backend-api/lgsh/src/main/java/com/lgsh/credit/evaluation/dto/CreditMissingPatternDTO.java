package com.lgsh.credit.evaluation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class CreditMissingPatternDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditMissingPatternItem {
        private Integer rownum;
        private String variableName;
        private Integer totalCount;
        private Integer missingCount;
        private Double missingRate;
        private String missingStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditMissingPatternResponse {
        private List<CreditMissingPatternItem> items;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditMissingPatternServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditMissingPatternResponse data;
    }
}
