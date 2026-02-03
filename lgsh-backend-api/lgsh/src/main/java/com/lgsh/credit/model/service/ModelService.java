package com.lgsh.credit.model.service;

import com.lgsh.credit.model.client.DjangoAiClient;
import com.lgsh.credit.model.dto.*;
import com.lgsh.credit.model.mapper.ModelMapper;
import com.lgsh.credit.model.vo.CreditModelVO;
import com.lgsh.credit.model.vo.ModelChangeHistVO;
import com.lgsh.credit.model.vo.ModelVariableVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.common.response.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 모델관리 Service
 * SP 호출 방식으로 구현
 * 기존 테이블 구조에 맞게 수정됨
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelService {

    private final ModelMapper modelMapper;
    private final DjangoAiClient djangoAiClient;

    /**
     * 모델 목록 조회
     */
    @Transactional(readOnly = true)
    public PageResponse<ModelListResponse> getModelList(ModelSearchRequest request, String companyId) {
        log.info("[Model] 모델 목록 조회: companyId={}, algorithmType={}, approvalStatus={}",
                companyId, request.getAlgorithmType(), request.getApprovalStatus());

        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("algorithmType", request.getAlgorithmType());
        params.put("modelType", request.getModelType());
        params.put("approvalStatus", request.getApprovalStatus());
        params.put("keyword", request.getKeyword());
        params.put("page", request.getPage() + 1);  // SP는 1부터 시작
        params.put("size", request.getSize());

        modelMapper.selectModelList(params);

        @SuppressWarnings("unchecked")
        List<CreditModelVO> resultList = (List<CreditModelVO>) params.get("result");

        if (resultList == null || resultList.isEmpty()) {
            return PageResponse.<ModelListResponse>builder()
                    .content(Collections.emptyList())
                    .totalCount(0L)
                    .page(request.getPage())
                    .size(request.getSize())
                    .totalPages(0)
                    .build();
        }

        Long totalCount = resultList.get(0).getTotalCount() != null
                ? resultList.get(0).getTotalCount().longValue() : 0L;

        List<ModelListResponse> content = resultList.stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());

        return PageResponse.<ModelListResponse>builder()
                .content(content)
                .totalCount(totalCount)
                .page(request.getPage())
                .size(request.getSize())
                .totalPages((int) Math.ceil((double) totalCount / request.getSize()))
                .build();
    }

    /**
     * 모델 상세 조회
     */
    @Transactional(readOnly = true)
    public ModelDetailResponse getModelDetail(String modelId) {
        log.info("[Model] 모델 상세 조회: modelId={}", modelId);

        Map<String, Object> params = new HashMap<>();
        params.put("modelId", modelId);

        modelMapper.selectModelDetail(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 모델 조회 실패: code={}, msg={}", resultCode, resultMsg);
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        @SuppressWarnings("unchecked")
        List<CreditModelVO> modelInfoList = (List<CreditModelVO>) params.get("modelInfo");
        @SuppressWarnings("unchecked")
        List<ModelVariableVO> variables = (List<ModelVariableVO>) params.get("variables");
        @SuppressWarnings("unchecked")
        List<ModelChangeHistVO> history = (List<ModelChangeHistVO>) params.get("history");

        if (modelInfoList == null || modelInfoList.isEmpty()) {
            throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
        }

        CreditModelVO vo = modelInfoList.get(0);
        return toDetailResponse(vo, variables, history);
    }

    /**
     * 모델 등록
     */
    @Transactional
    public ModelDetailResponse createModel(ModelCreateRequest request, String companyId, String regUserId) {
        log.info("[Model] 모델 등록: modelNm={}, algorithmType={}, companyId={}",
                request.getModelNm(), request.getAlgorithmType(), companyId);

        Map<String, Object> params = new HashMap<>();
        params.put("companyId", companyId);
        params.put("modelNm", request.getModelNm());
        params.put("modelType", request.getModelType());
        params.put("algorithmType", request.getAlgorithmType());
        params.put("regUserId", regUserId);

        modelMapper.insertModel(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");
        String modelId = (String) params.get("modelId");

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 모델 등록 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_MODEL_NAME);
            }
            throw new BusinessException(ErrorCode.MODEL_CREATE_FAILED);
        }

        log.info("[Model] 모델 등록 완료: modelId={}", modelId);
        return getModelDetail(modelId);
    }

    /**
     * 모델 수정
     */
    @Transactional
    public ModelDetailResponse updateModel(String modelId, ModelUpdateRequest request, String updUserId) {
        log.info("[Model] 모델 수정: modelId={}, modelNm={}", modelId, request.getModelNm());

        Map<String, Object> params = new HashMap<>();
        params.put("modelId", modelId);
        params.put("modelNm", request.getModelNm());
        params.put("modelType", request.getModelType());
        params.put("algorithmType", request.getAlgorithmType());
        params.put("updUserId", updUserId);

        modelMapper.updateModel(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 모델 수정 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
            } else if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.DUPLICATE_MODEL_NAME);
            }
            throw new BusinessException(ErrorCode.MODEL_UPDATE_FAILED);
        }

        log.info("[Model] 모델 수정 완료: modelId={}", modelId);
        return getModelDetail(modelId);
    }

    /**
     * 모델 학습 시작
     */
    @Transactional
    public ModelTrainStatusResponse startTraining(ModelTrainRequest request, String userId) {
        log.info("[Model] 모델 학습 시작: modelId={}", request.getModelId());

        // 1. 먼저 모델 정보 조회하여 알고리즘 타입 확인
        ModelDetailResponse modelDetail = getModelDetail(request.getModelId());
        String algorithmType = modelDetail.getAlgorithmType();

        // 2. 상태 변경 (DRAFT -> TRAINING)
        Map<String, Object> params = new HashMap<>();
        params.put("modelId", request.getModelId());
        params.put("newStatus", "TRAINING");
        params.put("changeType", "TRAIN_START");
        params.put("changeReason", "모델 학습 요청");
        params.put("updUserId", userId);

        modelMapper.updateModelStatus(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 학습 시작 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
            } else if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.INVALID_MODEL_STATUS);
            }
            throw new BusinessException(ErrorCode.MODEL_TRAIN_FAILED);
        }

        // 3. Django AI Engine 호출 (비동기) - 알고리즘 타입에 따라 분기
        triggerDjangoTraining(request.getModelId(), algorithmType, userId);

        log.info("[Model] 모델 학습 시작 완료: modelId={}, algorithmType={}", request.getModelId(), algorithmType);
        return getTrainStatus(request.getModelId());
    }

    /**
     * Django AI Engine 학습 트리거 (비동기)
     */
    private void triggerDjangoTraining(String modelId, String algorithmType, String userId) {
        CompletableFuture<Map<String, Object>> future;

        if ("XGBOOST".equalsIgnoreCase(algorithmType)) {
            // XGBoost 알고리즘 - 완전 분리된 API 호출
            log.info("[Model] XGBoost 학습 API 호출: modelId={}", modelId);
            future = djangoAiClient.startXgboostTraining(modelId, userId, null);
        } else {
            // 로지스틱 회귀 등 기타 알고리즘
            log.info("[Model] 로지스틱 회귀 학습 API 호출: modelId={}", modelId);
            future = djangoAiClient.startLogisticTraining(modelId, null, userId);
        }

        // 비동기 결과 처리 (학습 완료 시 콜백)
        future.whenComplete((result, throwable) -> {
            if (throwable != null) {
                log.error("[Model] Django 학습 실패: modelId={}, error={}", modelId, throwable.getMessage());
                updateTrainingStatus(modelId, "FAILED", "TRAIN_FAIL", "학습 실패: " + throwable.getMessage(), userId);
            } else {
                log.info("[Model] Django 학습 성공: modelId={}, result={}", modelId, result);
                // 학습 성공 시 메트릭스 업데이트
                processTrainingResult(modelId, result, userId);
            }
        });
    }

    /**
     * Django 학습 결과 처리
     */
    @SuppressWarnings("unchecked")
    private void processTrainingResult(String modelId, Map<String, Object> result, String userId) {
        try {
            // Django 응답에서 data 추출
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            if (data == null) {
                log.warn("[Model] Django 응답에 data 없음: modelId={}", modelId);
                updateTrainingStatus(modelId, "TRAINED", "TRAIN_COMPLETE", "학습 완료 (메트릭스 없음)", userId);
                return;
            }

            // 메트릭스 추출
            Map<String, Object> modelMetrics = (Map<String, Object>) data.get("modelMetrics");
            Map<String, Object> metricsData = new HashMap<>();

            // 학습 데이터 건수
            Object trainingDataCnt = data.get("trainingDataCnt");
            metricsData.put("trainingDataCnt", trainingDataCnt);

            // 모델 평가 지표
            if (modelMetrics != null) {
                metricsData.put("aucScore", modelMetrics.get("auc"));
                metricsData.put("ksStat", modelMetrics.get("ks_stat"));
                metricsData.put("giniCoef", modelMetrics.get("gini"));
            }

            // 모델 파일 경로 (있으면)
            metricsData.put("modelFilePath", data.get("modelFilePath"));

            log.info("[Model] 학습 메트릭스 업데이트: modelId={}, trainingDataCnt={}", modelId, trainingDataCnt);
            completeTraining(modelId, metricsData, userId);

        } catch (Exception e) {
            log.error("[Model] 학습 결과 처리 실패: modelId={}, error={}", modelId, e.getMessage(), e);
            updateTrainingStatus(modelId, "TRAINED", "TRAIN_COMPLETE", "학습 완료 (메트릭스 처리 실패)", userId);
        }
    }

    /**
     * 학습 상태 업데이트 (내부용)
     */
    private void updateTrainingStatus(String modelId, String newStatus, String changeType, String changeReason, String userId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("modelId", modelId);
            params.put("newStatus", newStatus);
            params.put("changeType", changeType);
            params.put("changeReason", changeReason);
            params.put("updUserId", userId);

            modelMapper.updateModelStatus(params);
            log.info("[Model] 학습 상태 업데이트: modelId={}, status={}", modelId, newStatus);
        } catch (Exception e) {
            log.error("[Model] 학습 상태 업데이트 실패: modelId={}, error={}", modelId, e.getMessage());
        }
    }

    /**
     * 학습 상태 조회
     * 현재 테이블에 학습 진행률 컬럼이 없으므로 approvalStatus 기반으로 상태 반환
     */
    @Transactional(readOnly = true)
    public ModelTrainStatusResponse getTrainStatus(String modelId) {
        log.info("[Model] 학습 상태 조회: modelId={}", modelId);

        ModelDetailResponse detail = getModelDetail(modelId);

        // 상태 기반 진행률 결정
        int progress = 0;
        String currentStep = "대기중";

        if ("TRAINING".equals(detail.getApprovalStatus())) {
            progress = 50;
            currentStep = "학습 진행중";
        } else if ("APPROVED".equals(detail.getApprovalStatus()) ||
                   "READY".equals(detail.getApprovalStatus())) {
            progress = 100;
            currentStep = "학습 완료";
        } else if ("DEPLOYED".equals(detail.getApprovalStatus())) {
            progress = 100;
            currentStep = "배포됨";
        } else if ("FAILED".equals(detail.getApprovalStatus())) {
            progress = 0;
            currentStep = "학습 실패";
        }

        List<ModelTrainStatusResponse.TrainStep> steps = Arrays.asList(
                ModelTrainStatusResponse.TrainStep.builder()
                        .step("Data Loading")
                        .status(progress >= 20 ? "COMPLETED" : (progress > 0 ? "IN_PROGRESS" : "PENDING"))
                        .duration(progress >= 20 ? 15 : null)
                        .build(),
                ModelTrainStatusResponse.TrainStep.builder()
                        .step("Data Preprocessing")
                        .status(progress >= 40 ? "COMPLETED" : (progress >= 20 ? "IN_PROGRESS" : "PENDING"))
                        .duration(progress >= 40 ? 45 : null)
                        .build(),
                ModelTrainStatusResponse.TrainStep.builder()
                        .step("Feature Engineering")
                        .status(progress >= 60 ? "COMPLETED" : (progress >= 40 ? "IN_PROGRESS" : "PENDING"))
                        .duration(progress >= 60 ? 60 : null)
                        .build(),
                ModelTrainStatusResponse.TrainStep.builder()
                        .step("Model Training")
                        .status(progress >= 80 ? "COMPLETED" : (progress >= 60 ? "IN_PROGRESS" : "PENDING"))
                        .duration(progress >= 80 ? 120 : null)
                        .build(),
                ModelTrainStatusResponse.TrainStep.builder()
                        .step("Model Evaluation")
                        .status(progress >= 100 ? "COMPLETED" : (progress >= 80 ? "IN_PROGRESS" : "PENDING"))
                        .duration(progress >= 100 ? 30 : null)
                        .build()
        );

        return ModelTrainStatusResponse.builder()
                .modelId(modelId)
                .modelNm(detail.getModelNm())
                .approvalStatus(detail.getApprovalStatus())
                .approvalStatusNm(detail.getApprovalStatusNm())
                .progress(progress)
                .currentStep(currentStep)
                .steps(steps)
                .trainingStartDt(null)
                .estimatedEndDt(null)
                .errorMessage(null)
                .build();
    }

    /**
     * 모델 배포
     */
    @Transactional
    public ModelDetailResponse deployModel(String modelId, ModelDeployRequest request, String userId) {
        log.info("[Model] 모델 배포: modelId={}", modelId);

        Map<String, Object> params = new HashMap<>();
        params.put("modelId", modelId);
        params.put("newStatus", "DEPLOYED");
        params.put("changeType", "DEPLOY");
        params.put("changeReason", request.getDeployReason() != null ? request.getDeployReason() : "운영 배포");
        params.put("updUserId", userId);

        modelMapper.updateModelStatus(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 모델 배포 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.MODEL_NOT_FOUND);
            } else if (resultCode != null && resultCode == -3) {
                throw new BusinessException(ErrorCode.INVALID_MODEL_STATUS);
            }
            throw new BusinessException(ErrorCode.MODEL_DEPLOY_FAILED);
        }

        log.info("[Model] 모델 배포 완료: modelId={}", modelId);
        return getModelDetail(modelId);
    }

    /**
     * 학습 완료 처리 (Django 콜백용)
     */
    @Transactional
    public void completeTraining(String modelId, Map<String, Object> metricsData, String userId) {
        log.info("[Model] 학습 완료 처리: modelId={}", modelId);

        Map<String, Object> params = new HashMap<>();
        params.put("modelId", modelId);
        params.put("trainingDataCnt", metricsData.get("trainingDataCnt"));
        params.put("aucScore", toBigDecimal(metricsData.get("aucScore")));
        params.put("ksStat", toBigDecimal(metricsData.get("ksStat")));
        params.put("giniCoef", toBigDecimal(metricsData.get("giniCoef")));
        params.put("modelFilePath", metricsData.get("modelFilePath"));
        params.put("updUserId", userId);

        modelMapper.updateModelMetrics(params);

        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;

        if (resultCode == null || resultCode != 0) {
            log.error("[Model] 학습 완료 처리 실패: modelId={}", modelId);
            throw new BusinessException(ErrorCode.MODEL_TRAIN_FAILED);
        }

        log.info("[Model] 학습 완료 처리 성공: modelId={}", modelId);
    }

    // ==================== Private Methods ====================

    private ModelListResponse toListResponse(CreditModelVO vo) {
        return ModelListResponse.builder()
                .modelId(vo.getModelId())
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .modelNm(vo.getModelNm())
                .modelType(vo.getModelType())
                .modelTypeNm(vo.getModelTypeNm())
                .modelVersion(vo.getModelVersion())
                .algorithmType(vo.getAlgorithmType())
                .algorithmTypeNm(vo.getAlgorithmTypeNm())
                .approvalStatus(vo.getApprovalStatus())
                .approvalStatusNm(vo.getApprovalStatusNm())
                .aucScore(vo.getAucScore())
                .ksStat(vo.getKsStat())
                .giniCoef(vo.getGiniCoef())
                .trainingDataCnt(vo.getTrainingDataCnt())
                .deployedDt(vo.getDeployedDt())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .build();
    }

    private ModelDetailResponse toDetailResponse(CreditModelVO vo, List<ModelVariableVO> variables,
                                                  List<ModelChangeHistVO> history) {
        return ModelDetailResponse.builder()
                .modelId(vo.getModelId())
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .modelNm(vo.getModelNm())
                .modelType(vo.getModelType())
                .modelTypeNm(vo.getModelTypeNm())
                .modelVersion(vo.getModelVersion())
                .algorithmType(vo.getAlgorithmType())
                .algorithmTypeNm(vo.getAlgorithmTypeNm())
                .modelFilePath(vo.getModelFilePath())
                .trainingDataCnt(vo.getTrainingDataCnt())
                .aucScore(vo.getAucScore())
                .ksStat(vo.getKsStat())
                .giniCoef(vo.getGiniCoef())
                .evalReportJson(vo.getEvalReportJson())
                .featureListJson(vo.getFeatureListJson())
                .approvalStatus(vo.getApprovalStatus())
                .approvalStatusNm(vo.getApprovalStatusNm())
                .approvedDt(vo.getApprovedDt())
                .deployedDt(vo.getDeployedDt())
                .retiredDt(vo.getRetiredDt())
                .useYn(vo.getUseYn())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .variables(variables)
                .changeHistory(history)
                .build();
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        return null;
    }
}
