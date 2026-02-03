package com.lgsh.credit.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 소분류 코드 등록/수정 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MinorCodeRequest {

    /**
     * 대분류 코드 (필수)
     */
    @NotBlank(message = "대분류 코드는 필수입니다")
    @Size(max = 50, message = "대분류 코드는 50자 이하여야 합니다")
    private String majorCode;

    /**
     * 소분류 코드 (등록 시 필수)
     */
    @NotBlank(message = "소분류 코드는 필수입니다")
    @Size(max = 50, message = "소분류 코드는 50자 이하여야 합니다")
    private String minorCode;

    /**
     * 소분류 코드명 (필수)
     */
    @NotBlank(message = "소분류 코드명은 필수입니다")
    @Size(max = 100, message = "소분류 코드명은 100자 이하여야 합니다")
    private String minorCodeNm;

    /**
     * 코드 설명
     */
    @Size(max = 500, message = "코드 설명은 500자 이하여야 합니다")
    private String minorCodeDesc;

    /**
     * 코드값 (시스템 사용)
     */
    @Size(max = 100, message = "코드값은 100자 이하여야 합니다")
    private String codeValue;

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

    /**
     * 확장속성1
     */
    @Size(max = 200, message = "확장속성1은 200자 이하여야 합니다")
    private String attr1;

    /**
     * 확장속성2
     */
    @Size(max = 200, message = "확장속성2는 200자 이하여야 합니다")
    private String attr2;

    /**
     * 확장속성3
     */
    @Size(max = 200, message = "확장속성3은 200자 이하여야 합니다")
    private String attr3;
}
