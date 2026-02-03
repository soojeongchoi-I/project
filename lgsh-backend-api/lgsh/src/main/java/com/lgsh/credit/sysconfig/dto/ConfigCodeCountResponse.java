package com.lgsh.credit.sysconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 환경설정이 있는 코드 카운트 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigCodeCountResponse {

    /** 대분류 코드 */
    private String majorCode;

    /** 소분류 코드 */
    private String minorCode;

    /** 설정 건수 */
    private Integer configCount;
}
