package com.lgsh.credit.company.controller;

import com.lgsh.credit.company.dto.CompanySettingsResponse;
import com.lgsh.credit.company.dto.LicenseUpdateRequest;
import com.lgsh.credit.company.service.CompanySettingsService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 원청사 설정 Controller
 * REST API 엔드포인트: /api/v1/companies/settings
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/companies/settings")
@RequiredArgsConstructor
public class CompanySettingsController {

    private final CompanySettingsService companySettingsService;

    /**
     * 원청사 설정 목록 조회
     * GET /api/v1/companies/settings?keyword={keyword}&companyType={companyType}&contractStatus={contractStatus}&useYn={useYn}&page={page}&size={size}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSettingsList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String companyType,
            @RequestParam(required = false) String contractStatus,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/companies/settings - keyword: {}, companyType: {}, contractStatus: {}, useYn: {}, page: {}, size: {}",
                keyword, companyType, contractStatus, useYn, page, size);

        Map<String, Object> result = companySettingsService.getSettingsList(
                keyword, companyType, contractStatus, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CMP_SET_001", "원청사 설정 목록 조회 성공", result)
        );
    }

    /**
     * 원청사 라이선스 정보 조회
     * GET /api/v1/companies/settings/{companyId}/license
     */
    @GetMapping("/{companyId}/license")
    public ResponseEntity<ApiResponse<CompanySettingsResponse>> getLicense(
            @PathVariable String companyId
    ) {
        log.info("[API] GET /api/v1/companies/settings/{}/license", companyId);

        CompanySettingsResponse response = companySettingsService.getLicense(companyId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CMP_SET_002", "라이선스 정보 조회 성공", response)
        );
    }

    /**
     * 원청사 라이선스 정보 수정
     * PUT /api/v1/companies/settings/{companyId}/license
     */
    @PutMapping("/{companyId}/license")
    public ResponseEntity<ApiResponse<Void>> updateLicense(
            @PathVariable String companyId,
            @Valid @RequestBody LicenseUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/companies/settings/{}/license - maxUsers: {}", companyId, request.getMaxUsers());

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        companySettingsService.updateLicense(companyId, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CMP_SET_003", "라이선스 정보 수정 성공")
        );
    }

    /**
     * 사용자 등록 전 라이선스 체크
     * GET /api/v1/companies/settings/{companyId}/license/check
     * 사용자 등록/회원가입 시 호출하여 라이선스 초과 여부 확인
     */
    @GetMapping("/{companyId}/license/check")
    public ResponseEntity<ApiResponse<Void>> checkLicense(
            @PathVariable String companyId
    ) {
        log.info("[API] GET /api/v1/companies/settings/{}/license/check", companyId);

        companySettingsService.checkLicense(companyId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CMP_SET_004", "라이선스 사용 가능")
        );
    }
}
