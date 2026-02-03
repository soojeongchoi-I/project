package com.lgsh.credit.company.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 원청사 설정(라이선스) VO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanySettingsVO {

    private String companyId;           // 원청사 ID
    private String companyNm;           // 원청사명
    private String companyType;         // 원청사 유형
    private String companyTypeNm;       // 원청사 유형명
    private String contractStatus;      // 계약 상태
    private String contractStatusNm;    // 계약 상태명
    private String useYn;               // 사용여부

    // 계약 기간
    private String contractStartDt;     // 계약 시작일
    private String contractEndDt;       // 계약 종료일
    private Integer daysUntilExpiry;    // 계약 만료까지 남은 일수

    // 라이선스 정보
    private Integer maxUsers;           // 최대 사용자 수
    private Integer currentUsers;       // 현재 사용자 수

    // Config 정보
    private Long configSeq;             // 설정 SEQ
    private String configType;          // 설정 유형
    private String configKey;           // 설정 키
    private String configValue;         // 설정 값
    private String configDesc;          // 설정 설명

    private String regUserId;           // 등록자 ID
    private String regDt;               // 등록일시
    private String updUserId;           // 수정자 ID
    private String updDt;               // 수정일시
}
