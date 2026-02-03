package com.lgsh.credit.company.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 라이선스 정보 수정 요청 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LicenseUpdateRequest {

    @NotNull(message = "최대 사용자 수는 필수입니다.")
    @Min(value = 1, message = "최대 사용자 수는 1 이상이어야 합니다.")
    private Integer maxUsers;           // 최대 사용자 수

    // 계약 기간
    private String contractStartDt;     // 계약 시작일 (YYYY-MM-DD)
    private String contractEndDt;       // 계약 종료일 (YYYY-MM-DD)
}
