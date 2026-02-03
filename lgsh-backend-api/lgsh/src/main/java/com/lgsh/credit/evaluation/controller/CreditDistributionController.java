package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditDistributionDTO;
import com.lgsh.credit.evaluation.service.CreditDistributionService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/credit")
@RequiredArgsConstructor
public class CreditDistributionController {

    private final CreditDistributionService creditDistributionService;

    @GetMapping("/distribution")
    public ResponseEntity<ApiResponse<CreditDistributionDTO.CreditDistributionResponse>> fetchDistribution() {
        CreditDistributionDTO.CreditDistributionServiceResult result = creditDistributionService.fetchDistribution();
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
