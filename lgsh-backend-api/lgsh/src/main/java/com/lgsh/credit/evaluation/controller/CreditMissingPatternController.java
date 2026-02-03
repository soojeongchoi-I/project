package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditMissingPatternDTO;
import com.lgsh.credit.evaluation.service.CreditMissingPatternService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analysis/missing")
@RequiredArgsConstructor
public class CreditMissingPatternController {

    private final CreditMissingPatternService creditMissingPatternService;

    @GetMapping("/{variableSeq}")
    public ResponseEntity<ApiResponse<CreditMissingPatternDTO.CreditMissingPatternResponse>> fetchMissingPatterns(
            @PathVariable("variableSeq") String variableSeq,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate
    ) {
        CreditMissingPatternDTO.CreditMissingPatternServiceResult result =
                creditMissingPatternService.fetchMissingPatterns(variableSeq, startDate, endDate);
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
