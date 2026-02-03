package com.lgsh.credit.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 원청사 등록/수정 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {

    /**
     * 원청사 ID (등록 시 필수)
     */
    @NotBlank(message = "원청사 ID는 필수입니다.")
    @Size(max = 20, message = "원청사 ID는 20자 이내로 입력해주세요.")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "원청사 ID는 영문 대문자, 숫자, 언더스코어만 사용 가능합니다.")
    private String companyId;

    /**
     * 원청사명
     */
    @NotBlank(message = "원청사명은 필수입니다.")
    @Size(max = 200, message = "원청사명은 200자 이내로 입력해주세요.")
    private String companyNm;

    /**
     * 원청사 유형 (공통코드 COMPANY_TYPE 기반으로 검증)
     */
    @NotBlank(message = "원청사 유형은 필수입니다.")
    private String companyType;

    /**
     * 사업자등록번호
     */
    @Size(max = 20, message = "사업자등록번호는 20자 이내로 입력해주세요.")
    private String businessNo;

    /**
     * 대표자명
     */
    @Size(max = 100, message = "대표자명은 100자 이내로 입력해주세요.")
    private String ceoNm;

    /**
     * 전화번호
     */
    @Size(max = 20, message = "전화번호는 20자 이내로 입력해주세요.")
    private String telNo;

    /**
     * 이메일
     */
    @Size(max = 100, message = "이메일은 100자 이내로 입력해주세요.")
    private String email;

    /**
     * 주소
     */
    @Size(max = 500, message = "주소는 500자 이내로 입력해주세요.")
    private String address;

    /**
     * DB 접속정보 (암호화)
     */
    @Size(max = 500, message = "DB 접속정보는 500자 이내로 입력해주세요.")
    private String dbConnectionInfo;

    /**
     * 서비스 URL
     */
    @Size(max = 200, message = "서비스 URL은 200자 이내로 입력해주세요.")
    private String serviceUrl;

    /**
     * 계약 시작일 (yyyy-MM-dd) - 필수
     */
    @NotBlank(message = "계약 시작일은 필수입니다.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "계약 시작일 형식이 올바르지 않습니다. (yyyy-MM-dd)")
    private String contractStartDt;

    /**
     * 계약 종료일 (yyyy-MM-dd) - 선택
     */
    @Pattern(regexp = "^$|^\\d{4}-\\d{2}-\\d{2}$", message = "계약 종료일 형식이 올바르지 않습니다. (yyyy-MM-dd)")
    private String contractEndDt;

    /**
     * 계약상태 (공통코드 CONTRACT_STATUS 기반으로 검증)
     */
    private String contractStatus;

    /**
     * 사용여부
     */
    @Pattern(regexp = "^[YN]$", message = "사용여부는 Y 또는 N이어야 합니다.")
    private String useYn;
}
