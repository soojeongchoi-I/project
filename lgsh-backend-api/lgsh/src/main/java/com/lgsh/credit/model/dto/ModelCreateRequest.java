package com.lgsh.credit.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 모델 등록 요청 DTO
 * 기존 테이블 구조에 맞게 수정됨
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelCreateRequest {

    @NotBlank(message = "모델명은 필수입니다")
    @Size(max = 100, message = "모델명은 100자 이내로 입력하세요")
    private String modelNm;             // 모델명

    @NotBlank(message = "모델 유형은 필수입니다")
    private String modelType;           // 모델 유형 (MAIN/CHALLENGER/REFERENCE)

    @NotBlank(message = "알고리즘은 필수입니다")
    private String algorithmType;       // 알고리즘 유형 (LOGISTIC/XGBOOST/TABNET)

    // 학습 시 사용될 하이퍼파라미터 (Django AI Engine 연동용)
    private Map<String, Object> hyperParameters;
}
