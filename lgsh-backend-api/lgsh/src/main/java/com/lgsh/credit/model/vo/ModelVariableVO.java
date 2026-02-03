package com.lgsh.credit.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 모델 변수 VO
 * 테이블: TB_MODEL_VARIABLE
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelVariableVO {

    private Long variableSeq;           // 변수 SEQ (PK)
    private String modelId;             // 모델 ID (PK)
    private String variableNm;          // 변수명
    private String variableType;        // 변수 타입 (NUMERIC/CATEGORICAL)
    private String encodingType;        // 인코딩 타입 (WOE/ONE-HOT/EMBEDDING)
    private Integer variableOrder;      // 변수 순서
    private BigDecimal weight;          // 가중치

    // 공통 필드
    private String useYn;               // 사용여부
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
    private String updUserId;           // 수정자 ID
    private LocalDateTime updDt;        // 수정일시
}
