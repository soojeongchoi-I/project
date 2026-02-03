package com.lgsh.credit.batch.controller;

import com.lgsh.credit.batch.dto.BatchHistoryResponse;
import com.lgsh.credit.batch.dto.BatchTriggerRequest;
import com.lgsh.credit.batch.dto.BatchTriggerResponse;
import com.lgsh.credit.batch.service.BatchService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 배치관리 Controller
 * REST API 엔드포인트: /api/v1/admin/batches
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    /**
     * 배치 실행 이력 목록 조회
     * GET /api/v1/admin/batches?batchType={batchType}&status={status}&startDtFrom={startDtFrom}&startDtTo={startDtTo}&page={page}&size={size}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBatchHistory(
            @RequestParam(required = false) String batchType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDtFrom,
            @RequestParam(required = false) String startDtTo,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/admin/batches - batchType: {}, status: {}, startDtFrom: {}, startDtTo: {}, page: {}, size: {}",
                batchType, status, startDtFrom, startDtTo, page, size);

        Map<String, Object> result = batchService.getBatchHistory(batchType, status, startDtFrom, startDtTo, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_BATCH_001", "배치 이력 목록 조회 성공", result)
        );
    }

    /**
     * 배치 실행 이력 상세 조회
     * GET /api/v1/admin/batches/{batchSeq}
     */
    @GetMapping("/{batchSeq}")
    public ResponseEntity<ApiResponse<BatchHistoryResponse>> getBatchDetail(
            @PathVariable Long batchSeq
    ) {
        log.info("[API] GET /api/v1/admin/batches/{}", batchSeq);

        BatchHistoryResponse response = batchService.getBatchDetail(batchSeq);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_BATCH_003", "배치 이력 상세 조회 성공", response)
        );
    }

    /**
     * 배치 수동 실행
     * POST /api/v1/admin/batches/trigger
     */
    @PostMapping("/trigger")
    public ResponseEntity<ApiResponse<BatchTriggerResponse>> triggerBatch(
            @Valid @RequestBody BatchTriggerRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/admin/batches/trigger - batchType: {}", request.getBatchType());

        String execUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        BatchTriggerResponse response = batchService.triggerBatch(request, execUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_BATCH_002", "배치 수동 실행 요청 성공", response));
    }

    /**
     * 배치 상태 업데이트 (외부 배치 프로그램에서 호출)
     * PUT /api/v1/admin/batches/{batchSeq}/status
     */
    @PutMapping("/{batchSeq}/status")
    public ResponseEntity<ApiResponse<Void>> updateBatchStatus(
            @PathVariable Long batchSeq,
            @RequestParam String status,
            @RequestParam(required = false) Integer totalCnt,
            @RequestParam(required = false) Integer successCnt,
            @RequestParam(required = false) Integer failCnt,
            @RequestParam(required = false) String errorMessage,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/admin/batches/{}/status - status: {}", batchSeq, status);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        batchService.updateBatchStatus(batchSeq, status, totalCnt, successCnt, failCnt, errorMessage, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_BATCH_004", "배치 상태 업데이트 성공")
        );
    }
}
