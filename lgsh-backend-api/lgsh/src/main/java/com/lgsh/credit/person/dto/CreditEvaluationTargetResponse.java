package com.lgsh.credit.person.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditEvaluationTargetResponse {
    private String personId;
    private String personNo;
    private String personNm;
    private String mobileNo;
    private String personGrp;
    private String personGrpNm;
    private String useYn;
    private Integer recentScore;
    private String recentScoreDt;
}
