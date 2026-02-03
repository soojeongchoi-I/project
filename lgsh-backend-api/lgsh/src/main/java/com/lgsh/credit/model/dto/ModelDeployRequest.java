package com.lgsh.credit.model.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 모델 배포 요청 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelDeployRequest {

    @Size(max = 1000, message = "배포 사유는 1000자 이내로 입력하세요")
    private String deployReason;        // 배포 사유
}
