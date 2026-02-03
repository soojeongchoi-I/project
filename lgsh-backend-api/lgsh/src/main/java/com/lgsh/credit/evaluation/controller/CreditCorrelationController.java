package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditCorrelationDTO;
import com.lgsh.credit.evaluation.service.CreditCorrelationService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class CreditCorrelationController {

    private final CreditCorrelationService creditCorrelationService;

    @GetMapping
    public ResponseEntity<ApiResponse<CreditCorrelationDTO.CreditCorrelationResponse>> fetchCorrelation(
            @RequestParam(value = "modelId", required = false) String modelId
    ) {
        CreditCorrelationDTO.CreditCorrelationServiceResult result = creditCorrelationService.fetchCorrelation(modelId);
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
