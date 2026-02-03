package com.lgsh.credit.sysconfig.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 환경설정 등록/수정 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysConfigRequest {

    @NotBlank(message = "대분류 코드는 필수입니다")
    @Size(max = 20, message = "대분류 코드는 20자 이하입니다")
    private String majorCode;

    @NotBlank(message = "소분류 코드는 필수입니다")
    @Size(max = 20, message = "소분류 코드는 20자 이하입니다")
    private String minorCode;

    @NotBlank(message = "설정키는 필수입니다")
    @Size(max = 100, message = "설정키는 100자 이하입니다")
    private String configKey;

    @NotBlank(message = "설정값은 필수입니다")
    @Size(max = 500, message = "설정값은 500자 이하입니다")
    private String configValue;

    @Size(max = 500, message = "설명은 500자 이하입니다")
    private String configDesc;

    /** 데이터타입 (STRING/NUMBER/DATE/BOOLEAN) */
    private String dataType;

    /** 최소값 */
    private String minValue;

    /** 최대값 */
    private String maxValue;

    /** 유효값 목록 (콤마 구분) */
    private String validValues;

    /** 기본값 */
    private String defaultValue;

    /** 수정가능 여부 (Y/N) */
    private String editableYn;

    /** 사용여부 (Y/N) */
    private String useYn;
}
