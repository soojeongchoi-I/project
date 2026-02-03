package com.lgsh.credit.evaluation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class CreditOutlierDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditOutlierItem {
        private Integer rownum;
        private String personId;
        private String personName;
        private Double variableValue;
        private Double zScore;
        private Boolean isOutlier;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditOutlierSummary {
        private Integer totalCount;
        private Integer outlierCount;
        private String method;
        private Double threshold;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditOutlierResponse {
        private List<CreditOutlierItem> outliers;
        private CreditOutlierSummary summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditOutlierServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditOutlierResponse data;
    }
}
