package com.lgsh.credit.company.dto;

import com.lgsh.credit.company.vo.CompanyVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.format.DateTimeFormatter;

/**
 * 원청사 조회 응답 DTO
 */
@Getter
@Builder
@AllArgsConstructor
public class CompanyResponse {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String companyId;
    private String companyNm;
    private String companyType;
    private String companyTypeNm;
    private String businessNo;
    private String ceoNm;
    private String telNo;
    private String email;
    private String address;
    private String dbConnectionInfo;
    private String serviceUrl;
    private String contractStartDt;
    private String contractEndDt;
    private String contractStatus;
    private String contractStatusNm;
    private String useYn;
    private String regUserId;
    private String regDt;
    private String updUserId;
    private String updDt;

    /**
     * VO를 Response DTO로 변환
     */
    public static CompanyResponse from(CompanyVO vo) {
        return CompanyResponse.builder()
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .companyType(vo.getCompanyType())
                .companyTypeNm(vo.getCompanyTypeNm())
                .businessNo(vo.getBusinessNo())
                .ceoNm(vo.getCeoNm())
                .telNo(vo.getTelNo())
                .email(vo.getEmail())
                .address(vo.getAddress())
                .dbConnectionInfo(vo.getDbConnectionInfo())
                .serviceUrl(vo.getServiceUrl())
                .contractStartDt(vo.getContractStartDt() != null ? vo.getContractStartDt().format(DATE_FORMATTER) : null)
                .contractEndDt(vo.getContractEndDt() != null ? vo.getContractEndDt().format(DATE_FORMATTER) : null)
                .contractStatus(vo.getContractStatus())
                .contractStatusNm(vo.getContractStatusNm())
                .useYn(vo.getUseYn())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt() != null ? vo.getRegDt().format(DATETIME_FORMATTER) : null)
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt() != null ? vo.getUpdDt().format(DATETIME_FORMATTER) : null)
                .build();
    }
}
