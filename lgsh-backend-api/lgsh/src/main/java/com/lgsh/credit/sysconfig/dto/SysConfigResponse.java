package com.lgsh.credit.sysconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 환경설정 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysConfigResponse {

    /** 대분류 코드 */
    private String majorCode;

    /** 소분류 코드 */
    private String minorCode;

    /** 설정키 */
    private String configKey;

    /** 설정값 */
    private String configValue;

    /** 설정 설명 */
    private String configDesc;

    /** 데이터타입 (STRING/NUMBER/DATE/BOOLEAN) */
    private String dataType;

    /** 최소값 */
    private String minValue;

    /** 최대값 */
    private String maxValue;

    /** 유효값 목록 */
    private String validValues;

    /** 기본값 */
    private String defaultValue;

    /** 수정가능 여부 */
    private String editableYn;

    /** 사용여부 */
    private String useYn;

    /** 등록자 ID */
    private String regUserId;

    /** 등록일시 */
    private LocalDateTime regDt;

    /** 수정자 ID */
    private String updUserId;

    /** 수정일시 */
    private LocalDateTime updDt;

    /** 대분류 코드명 */
    private String majorCodeNm;

    /** 소분류 코드명 */
    private String minorCodeNm;

    /** 전체 건수 (페이징용) */
    private Integer totalCount;
}
