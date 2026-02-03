package com.lgsh.credit.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 신용평가 모델 VO
 * 테이블: TB_CREDIT_MODEL
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditModelVO {

    // 기본 정보
    private String modelId;             // 모델 ID
    private String companyId;           // 원청사 ID
    private String companyNm;           // 원청사명 (조인)
    private String modelNm;             // 모델명
    private String modelType;           // 모델 유형 (MAIN/CHALLENGER/REFERENCE)
    private String modelTypeNm;         // 모델 유형명 (조인)
    private String modelVersion;        // 모델 버전
    private String algorithmType;       // 알고리즘 유형
    private String algorithmTypeNm;     // 알고리즘 유형명 (조인)
    private String modelFilePath;       // 모델 파일 경로

    // 성능 지표
    private Integer trainingDataCnt;    // 학습 데이터 건수
    private BigDecimal aucScore;        // AUC 성능지표
    private BigDecimal ksStat;          // KS 통계량
    private BigDecimal giniCoef;        // 지니계수

    // 리포트 (JSON)
    private String evalReportJson;      // 상세 평가 리포트
    private String featureListJson;     // 학습 변수 목록

    // 상태 정보
    private String approvalStatus;      // 승인 상태 (DRAFT/APPROVED/DEPLOYED)
    private String approvalStatusNm;    // 승인 상태명 (조인)
    private LocalDateTime approvedDt;   // 승인일시
    private LocalDateTime deployedDt;   // 배포일시
    private LocalDateTime retiredDt;    // 폐기일시

    // 공통 필드
    private String useYn;               // 사용여부
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
    private String updUserId;           // 수정자 ID
    private LocalDateTime updDt;        // 수정일시

    // 페이징용
    private Integer totalCount;         // 전체 건수
}
