package com.lgsh.credit.batch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 배치 수동 실행 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchTriggerRequest {

    /**
     * 배치 유형 (필수)
     */
    @NotBlank(message = "배치 유형은 필수입니다.")
    @Size(max = 50, message = "배치 유형은 50자 이내로 입력해주세요.")
    private String batchType;

    /**
     * 데이터 분류 (선택)
     */
    @Size(max = 100, message = "데이터 분류는 100자 이내로 입력해주세요.")
    private String dataClass;
}
