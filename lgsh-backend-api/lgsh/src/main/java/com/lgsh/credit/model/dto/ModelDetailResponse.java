package com.lgsh.credit.model.dto;

import com.lgsh.credit.model.vo.ModelChangeHistVO;
import com.lgsh.credit.model.vo.ModelVariableVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 모델 상세 응답 DTO
 * 기존 테이블 구조에 맞게 수정됨
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelDetailResponse {

    // 기본 정보
    private String modelId;             // 모델 ID
    private String companyId;           // 원청사 ID
    private String companyNm;           // 원청사명
    private String modelNm;             // 모델명
    private String modelType;           // 모델 유형
    private String modelTypeNm;         // 모델 유형명
    private String modelVersion;        // 모델 버전
    private String algorithmType;       // 알고리즘 유형
    private String algorithmTypeNm;     // 알고리즘 유형명
    private String modelFilePath;       // 모델 파일 경로

    // 성능 지표
    private Integer trainingDataCnt;    // 학습 데이터 건수
    private BigDecimal aucScore;        // AUC 성능지표
    private BigDecimal ksStat;          // KS 통계량
    private BigDecimal giniCoef;        // 지니계수

    // JSON 데이터 (상세 정보)
    private String evalReportJson;      // 상세 평가 리포트 JSON
    private String featureListJson;     // 학습 변수 목록 JSON

    // 상태 정보
    private String approvalStatus;      // 승인 상태 (DRAFT/APPROVED/DEPLOYED)
    private String approvalStatusNm;    // 승인 상태명
    private LocalDateTime approvedDt;   // 승인일시
    private LocalDateTime deployedDt;   // 배포일시
    private LocalDateTime retiredDt;    // 폐기일시

    // 공통 필드
    private String useYn;               // 사용여부
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
    private String updUserId;           // 수정자 ID
    private LocalDateTime updDt;        // 수정일시

    // 연관 데이터
    private List<ModelVariableVO> variables;      // 모델 변수 목록
    private List<ModelChangeHistVO> changeHistory;  // 변경 이력
}
