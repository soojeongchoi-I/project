package com.lgsh.credit.evaluation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class CreditBasicStatsDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditBasicStatsVariable {
        private String name;
        private String displayName;
        private Integer count;
        private Double mean;
        private Double median;
        private Double min;
        private Double max;
        private Double stddev;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditBasicStatsResponse {
        private Integer page;
        private Integer size;
        private Integer total;
        private Integer totalPages;
        private Integer totalRows;
        private List<CreditBasicStatsVariable> variables;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditBasicStatsServiceResult {
        private boolean success;
        private String code;
        private String message;
        private CreditBasicStatsResponse data;
    }
}
