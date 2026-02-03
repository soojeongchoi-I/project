package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditOutlierDTO;
import com.lgsh.credit.evaluation.service.CreditOutlierService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analysis/outliers")
@RequiredArgsConstructor
public class CreditOutlierController {

    private final CreditOutlierService creditOutlierService;

    @GetMapping("/{variableSeq}")
    public ResponseEntity<ApiResponse<CreditOutlierDTO.CreditOutlierResponse>> fetchOutliers(
            @PathVariable("variableSeq") String variableSeq,
            @RequestParam(value = "method", required = false) String method,
            @RequestParam(value = "threshold", required = false) Double threshold
    ) {
        CreditOutlierDTO.CreditOutlierServiceResult result =
                creditOutlierService.fetchOutliers(variableSeq, method, threshold);
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
