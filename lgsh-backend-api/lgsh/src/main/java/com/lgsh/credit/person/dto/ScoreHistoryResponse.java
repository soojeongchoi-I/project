package com.lgsh.credit.person.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreHistoryResponse {
    private Long scoreSeq;
    private String evalDt;
    private Integer creditScore;
    private String creditGrade;
    private String scoreReason;
}
