package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditBasicStatsDTO;
import com.lgsh.credit.evaluation.service.CreditBasicStatsService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analysis/basic-stats")
@RequiredArgsConstructor
public class CreditBasicStatsController {

    private final CreditBasicStatsService creditBasicStatsService;

    @GetMapping
    public ResponseEntity<ApiResponse<CreditBasicStatsDTO.CreditBasicStatsResponse>> fetchBasicStats(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "modelId", required = false) String modelId
    ) {
        CreditBasicStatsDTO.CreditBasicStatsServiceResult result =
                creditBasicStatsService.fetchBasicStats(page, size, search, modelId);
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
