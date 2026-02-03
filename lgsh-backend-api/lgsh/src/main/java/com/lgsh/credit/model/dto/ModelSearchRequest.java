package com.lgsh.credit.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 모델 검색 요청 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelSearchRequest {

    private String companyId;           // 원청사 ID
    private String algorithmType;       // 알고리즘 유형
    private String modelType;           // 모델 유형
    private String approvalStatus;      // 승인 상태
    private String keyword;             // 검색어 (모델명)

    @Builder.Default
    private Integer page = 0;           // 페이지 번호 (0부터 시작)
    @Builder.Default
    private Integer size = 20;          // 페이지 크기
}
