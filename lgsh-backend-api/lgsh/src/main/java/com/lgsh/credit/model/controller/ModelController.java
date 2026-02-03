package com.lgsh.credit.model.controller;

import com.lgsh.credit.model.dto.*;
import com.lgsh.credit.model.service.ModelService;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.common.response.PageResponse;
import com.lgsh.global.security.domain.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 모델관리 Controller
 * /api/v1/models
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;

    /**
     * [API-MODEL-LIST] 모델 목록 조회
     * GET /api/v1/models
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'USER')")
    public ApiResponse<PageResponse<ModelListResponse>> getModelList(
            @ModelAttribute ModelSearchRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-LIST] 모델 목록 조회 요청: userId={}", userDetails.getUsername());

        String companyId = userDetails.getCompanyId();
        PageResponse<ModelListResponse> result = modelService.getModelList(request, companyId);

        return ApiResponse.success(result);
    }

    /**
     * [API-MODEL-RGST] 모델 등록
     * POST /api/v1/models
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ApiResponse<ModelDetailResponse> createModel(
            @Valid @RequestBody ModelCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-RGST] 모델 등록 요청: userId={}, modelNm={}",
                userDetails.getUsername(), request.getModelNm());

        String companyId = userDetails.getCompanyId();
        String userId = userDetails.getUsername();
        ModelDetailResponse result = modelService.createModel(request, companyId, userId);

        return ApiResponse.success("SUCCESS", "모델이 등록되었습니다.", result);
    }

    /**
     * [API-MODEL-GET] 모델 상세 조회
     * GET /api/v1/models/{modelId}
     */
    @GetMapping("/{modelId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'USER')")
    public ApiResponse<ModelDetailResponse> getModel(
            @PathVariable String modelId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-GET] 모델 상세 조회 요청: userId={}, modelId={}",
                userDetails.getUsername(), modelId);

        ModelDetailResponse result = modelService.getModelDetail(modelId);
        return ApiResponse.success(result);
    }

    /**
     * [API-MODEL-UPD] 모델 수정
     * PUT /api/v1/models/{modelId}
     */
    @PutMapping("/{modelId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ApiResponse<ModelDetailResponse> updateModel(
            @PathVariable String modelId,
            @Valid @RequestBody ModelUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-UPD] 모델 수정 요청: userId={}, modelId={}",
                userDetails.getUsername(), modelId);

        String userId = userDetails.getUsername();
        ModelDetailResponse result = modelService.updateModel(modelId, request, userId);

        return ApiResponse.success("SUCCESS", "모델이 수정되었습니다.", result);
    }

    /**
     * [API-MODEL-TRAIN] 모델 학습 실행
     * POST /api/v1/models/train
     */
    @PostMapping("/train")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ApiResponse<ModelTrainStatusResponse> trainModel(
            @Valid @RequestBody ModelTrainRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-TRAIN] 모델 학습 요청: userId={}, modelId={}",
                userDetails.getUsername(), request.getModelId());

        String userId = userDetails.getUsername();
        ModelTrainStatusResponse result = modelService.startTraining(request, userId);

        return ApiResponse.success("SUCCESS", "모델 학습이 시작되었습니다.", result);
    }

    /**
     * [API-MODEL-TRAIN-STAT] 학습 상태 조회
     * GET /api/v1/models/train/{modelId}
     */
    @GetMapping("/train/{modelId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'USER')")
    public ApiResponse<ModelTrainStatusResponse> getTrainStatus(
            @PathVariable String modelId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-TRAIN-STAT] 학습 상태 조회 요청: userId={}, modelId={}",
                userDetails.getUsername(), modelId);

        ModelTrainStatusResponse result = modelService.getTrainStatus(modelId);
        return ApiResponse.success(result);
    }

    /**
     * [API-MODEL-DEPLOY] 운영 모델 배포
     * PUT /api/v1/models/{modelId}/deploy
     */
    @PutMapping("/{modelId}/deploy")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ModelDetailResponse> deployModel(
            @PathVariable String modelId,
            @Valid @RequestBody ModelDeployRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        log.info("[API-MODEL-DEPLOY] 모델 배포 요청: userId={}, modelId={}",
                userDetails.getUsername(), modelId);

        String userId = userDetails.getUsername();
        ModelDetailResponse result = modelService.deployModel(modelId, request, userId);

        return ApiResponse.success("SUCCESS", "모델이 운영 환경에 배포되었습니다.", result);
    }
}
