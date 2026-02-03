package com.lgsh.credit.person.vo;

import lombok.Data;

@Data
public class PersonVo {
    // Parameters for SP call
    private String personId;
    private String companyId;
    private String personNo;
    private String personNm;
    private String personNmEng;
    private String gender;
    private String birthDt;
    private String mobileNo;
    private String telNo;
    private String email;
    private String address;
    private String jobCode;
    private Long annualIncome;
    private String personGrp;
    private String regUserId;
    private String updUserId;

    // Detail
    private String marriageYn;
    private Integer childrenCnt;
    private String educationCode;
    private String homeTypeCode;
    private String carYn;
    private Long assetAmt;
    private Long debtAmt;
    private Integer creditCardCnt;
    private String notes;

    // OUT params
    private String oPersonId;
    private String oErrCode;
    private String oErrMsg;
}
