package com.lgsh.credit.company.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 원청사 VO (Value Object)
 * TB_COMPANY 테이블과 1:1 매핑
 */
@Getter
@Builder
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CompanyVO {

    /**
     * 원청사 ID (PK)
     */
    private String companyId;

    /**
     * 원청사명
     */
    private String companyNm;

    /**
     * 원청사 유형 (SELF/DEMO/PROD)
     */
    private String companyType;

    /**
     * 원청사 유형명 (조인 조회용)
     */
    private String companyTypeNm;

    /**
     * 사업자등록번호
     */
    private String businessNo;

    /**
     * 대표자명
     */
    private String ceoNm;

    /**
     * 전화번호
     */
    private String telNo;

    /**
     * 이메일
     */
    private String email;

    /**
     * 주소
     */
    private String address;

    /**
     * DB 접속정보 (암호화)
     */
    private String dbConnectionInfo;

    /**
     * 서비스 URL
     */
    private String serviceUrl;

    /**
     * 계약 시작일
     */
    private LocalDate contractStartDt;

    /**
     * 계약 종료일
     */
    private LocalDate contractEndDt;

    /**
     * 계약상태 (계산된 값: 계약중/만료/대기)
     */
    private String contractStatus;

    /**
     * 계약상태명 (조인 조회용)
     */
    private String contractStatusNm;

    /**
     * 사용여부 ('Y'/'N')
     */
    private String useYn;

    /**
     * 등록자 ID
     */
    private String regUserId;

    /**
     * 등록일시
     */
    private LocalDateTime regDt;

    /**
     * 수정자 ID
     */
    private String updUserId;

    /**
     * 수정일시
     */
    private LocalDateTime updDt;

    /**
     * 전체 건수 (페이징용)
     */
    private Integer totalCount;
}
