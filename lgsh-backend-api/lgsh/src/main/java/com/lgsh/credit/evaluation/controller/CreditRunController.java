package com.lgsh.credit.evaluation.controller;

import com.lgsh.credit.evaluation.dto.CreditRunDTO;
import com.lgsh.credit.evaluation.service.CreditRunService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/credit")
@RequiredArgsConstructor
public class CreditRunController {

    private final CreditRunService creditRunService;

    @PostMapping("/run")
    public ResponseEntity<ApiResponse<CreditRunDTO.CreditRunResponse>> runCredit(
            @Valid @RequestBody CreditRunDTO.CreditRunRequest request) {
        CreditRunDTO.CreditRunServiceResult result = creditRunService.runCredit(request);
        if (!result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.error(result.getCode(), result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getData()));
    }
}
