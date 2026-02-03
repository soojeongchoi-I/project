package com.lgsh.credit.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 모델 수정 요청 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelUpdateRequest {

    @NotBlank(message = "모델명은 필수입니다")
    private String modelNm;             // 모델명

    @NotBlank(message = "모델 유형은 필수입니다")
    private String modelType;           // 모델 유형 (MAIN/CHALLENGER/REFERENCE)

    @NotBlank(message = "알고리즘은 필수입니다")
    private String algorithmType;       // 알고리즘 유형 (LOGISTIC/XGBOOST/TABNET)
}
