package com.lgsh.credit.company.dto;

import com.lgsh.credit.company.vo.CompanySettingsVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 원청사 설정(라이선스) 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanySettingsResponse {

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
    private Double usageRate;           // 사용률 (%)
    private Integer availableUsers;     // 가용 사용자 수

    private String regDt;               // 등록일시
    private String updDt;               // 수정일시

    /**
     * VO -> Response 변환
     */
    public static CompanySettingsResponse from(CompanySettingsVO vo) {
        if (vo == null) return null;

        int maxUsers = vo.getMaxUsers() != null ? vo.getMaxUsers() : 0;
        int currentUsers = vo.getCurrentUsers() != null ? vo.getCurrentUsers() : 0;
        int availableUsers = maxUsers - currentUsers;
        double usageRate = maxUsers > 0 ? (currentUsers * 100.0 / maxUsers) : 0;

        return CompanySettingsResponse.builder()
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .companyType(vo.getCompanyType())
                .companyTypeNm(vo.getCompanyTypeNm())
                .contractStatus(vo.getContractStatus())
                .contractStatusNm(vo.getContractStatusNm())
                .useYn(vo.getUseYn())
                .contractStartDt(vo.getContractStartDt())
                .contractEndDt(vo.getContractEndDt())
                .daysUntilExpiry(vo.getDaysUntilExpiry())
                .maxUsers(maxUsers)
                .currentUsers(currentUsers)
                .usageRate(Math.round(usageRate * 100.0) / 100.0)  // 소수점 2자리
                .availableUsers(Math.max(0, availableUsers))
                .regDt(vo.getRegDt())
                .updDt(vo.getUpdDt())
                .build();
    }
}
