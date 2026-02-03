package com.lgsh.credit.file.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일 설정 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileConfigResponse {

    private String configKey;       // 설정 키
    private String configValue;     // 설정 값
    private String configDesc;      // 설정 설명
    private String dataType;        // 데이터 타입
    private String minValue;        // 최소값
    private String maxValue;        // 최대값
    private String defaultValue;    // 기본값
}
