package com.lgsh.credit.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 모델 목록 응답 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelListResponse {

    private String modelId;             // 모델 ID
    private String companyId;           // 원청사 ID
    private String companyNm;           // 원청사명
    private String modelNm;             // 모델명
    private String modelType;           // 모델 유형
    private String modelTypeNm;         // 모델 유형명
    private String modelVersion;        // 모델 버전
    private String algorithmType;       // 알고리즘 유형
    private String algorithmTypeNm;     // 알고리즘 유형명
    private String approvalStatus;      // 승인 상태
    private String approvalStatusNm;    // 승인 상태명

    // 성능 지표
    private BigDecimal aucScore;        // AUC 성능지표
    private BigDecimal ksStat;          // KS 통계량
    private BigDecimal giniCoef;        // 지니계수
    private Integer trainingDataCnt;    // 학습 데이터 건수

    // 일시 정보
    private LocalDateTime deployedDt;   // 배포일시
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
}
