package com.lgsh.credit.person.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonDetailResponse {
    // [Section A] Basic Info
    private String personNm;
    private String personNo;
    private String mobileNo;
    private String email;
    private String personGrpNm;
    private String regDt;

    // [Section B] Detail Info
    private String marriageYn;
    private String jobCode;
    private Long annualIncome;
    private String address;
    private String notes;

    // [Section C] Credit Status
    private Integer creditScore;
    private String creditGrade;
    private String scoreDt;
}
