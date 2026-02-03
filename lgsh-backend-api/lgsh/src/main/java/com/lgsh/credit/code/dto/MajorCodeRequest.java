package com.lgsh.credit.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 대분류 코드 등록/수정 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MajorCodeRequest {

    /**
     * 대분류 코드 (등록 시 필수)
     */
    @NotBlank(message = "대분류 코드는 필수입니다")
    @Size(max = 50, message = "대분류 코드는 50자 이하여야 합니다")
    private String majorCode;

    /**
     * 대분류 코드명 (필수)
     */
    @NotBlank(message = "대분류 코드명은 필수입니다")
    @Size(max = 100, message = "대분류 코드명은 100자 이하여야 합니다")
    private String majorCodeNm;

    /**
     * 코드 설명
     */
    @Size(max = 500, message = "코드 설명은 500자 이하여야 합니다")
    private String majorCodeDesc;

    /**
     * 시스템코드여부 ('Y'/'N'), 기본값 'N'
     */
    @Size(max = 1, message = "시스템코드여부는 1자리여야 합니다")
    private String sysYn;

    /**
     * 사용여부 ('Y'/'N'), 기본값 'Y'
     */
    @Size(max = 1, message = "사용여부는 1자리여야 합니다")
    private String useYn;

    /**
     * 정렬순서
     */
    private Integer sortOrder;
}
