package com.lgsh.credit.sysconfig.controller;

import com.lgsh.credit.sysconfig.dto.ConfigCodeCountResponse;
import com.lgsh.credit.sysconfig.dto.SysConfigRequest;
import com.lgsh.credit.sysconfig.dto.SysConfigResponse;
import com.lgsh.credit.sysconfig.service.SysConfigAdminService;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 시스템 환경설정 관리 Controller
 * REST API 엔드포인트: /api/v1/admin/configs
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/configs")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigAdminService sysConfigAdminService;

    // ========================================
    // 환경설정 조회 API
    // ========================================

    /**
     * 환경설정 목록 조회
     * GET /api/v1/admin/configs
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigList(
            @RequestParam(required = false) String majorCode,
            @RequestParam(required = false) String minorCode,
            @RequestParam(required = false) String configKey,
            @RequestParam(required = false) String dataType,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/admin/configs - majorCode: {}, minorCode: {}, page: {}, size: {}",
                majorCode, minorCode, page, size);

        Map<String, Object> result = sysConfigAdminService.getConfigAll(
                majorCode, minorCode, configKey, dataType, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_001", "환경설정 목록 조회 성공", result)
        );
    }

    /**
     * 특정 마이너코드의 환경설정 목록 조회
     * GET /api/v1/admin/configs/{majorCode}/{minorCode}
     */
    @GetMapping("/{majorCode}/{minorCode}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigByMinorCode(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/admin/configs/{}/{} - page: {}, size: {}",
                majorCode, minorCode, page, size);

        Map<String, Object> result = sysConfigAdminService.getConfigList(
                majorCode, minorCode, null, null, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_001", "환경설정 목록 조회 성공", result)
        );
    }

    /**
     * 환경설정 단건 조회
     * GET /api/v1/admin/configs/{majorCode}/{minorCode}/{configKey}
     */
    @GetMapping("/{majorCode}/{minorCode}/{configKey}")
    public ResponseEntity<ApiResponse<SysConfigResponse>> getConfigDetail(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @PathVariable String configKey
    ) {
        log.info("[API] GET /api/v1/admin/configs/{}/{}/{}", majorCode, minorCode, configKey);

        SysConfigResponse config = sysConfigAdminService.getConfigDetail(majorCode, minorCode, configKey);

        if (config == null) {
            return ResponseEntity.ok(
                    ApiResponse.error("ERR_CFG_001", "환경설정을 찾을 수 없습니다.")
            );
        }

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_002", "환경설정 조회 성공", config)
        );
    }

    // ========================================
    // 환경설정 관리 API
    // ========================================

    /**
     * 환경설정 등록
     * POST /api/v1/admin/configs
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createConfig(
            @Valid @RequestBody SysConfigRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/admin/configs - majorCode: {}, minorCode: {}, configKey: {}",
                request.getMajorCode(), request.getMinorCode(), request.getConfigKey());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysConfigAdminService.createConfig(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_CFG_003", "환경설정이 등록되었습니다."));
    }

    /**
     * 환경설정 수정
     * PUT /api/v1/admin/configs/{majorCode}/{minorCode}/{configKey}
     */
    @PutMapping("/{majorCode}/{minorCode}/{configKey}")
    public ResponseEntity<ApiResponse<Void>> updateConfig(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @PathVariable String configKey,
            @Valid @RequestBody SysConfigRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/admin/configs/{}/{}/{}", majorCode, minorCode, configKey);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysConfigAdminService.updateConfig(majorCode, minorCode, configKey, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_004", "환경설정이 수정되었습니다.")
        );
    }

    /**
     * 환경설정 삭제
     * DELETE /api/v1/admin/configs/{majorCode}/{minorCode}/{configKey}
     */
    @DeleteMapping("/{majorCode}/{minorCode}/{configKey}")
    public ResponseEntity<ApiResponse<Void>> deleteConfig(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @PathVariable String configKey,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/admin/configs/{}/{}/{}", majorCode, minorCode, configKey);

        String delUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        sysConfigAdminService.deleteConfig(majorCode, minorCode, configKey, delUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_005", "환경설정이 삭제되었습니다.")
        );
    }

    // ========================================
    // 코드별 설정 존재 여부 조회 API
    // ========================================

    /**
     * 환경설정이 있는 마이너코드 목록 조회
     * GET /api/v1/admin/configs/minor-codes
     * GET /api/v1/admin/configs/minor-codes?majorCode=AUTH
     */
    @GetMapping("/minor-codes")
    public ResponseEntity<ApiResponse<List<ConfigCodeCountResponse>>> getMinorCodesWithConfig(
            @RequestParam(required = false) String majorCode
    ) {
        log.info("[API] GET /api/v1/admin/configs/minor-codes - majorCode: {}", majorCode);

        List<ConfigCodeCountResponse> result = sysConfigAdminService.getMinorCodesWithConfig(majorCode);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_006", "마이너코드 목록 조회 성공", result)
        );
    }

    /**
     * 환경설정이 있는 메이저코드 목록 조회
     * GET /api/v1/admin/configs/major-codes
     */
    @GetMapping("/major-codes")
    public ResponseEntity<ApiResponse<List<ConfigCodeCountResponse>>> getMajorCodesWithConfig() {
        log.info("[API] GET /api/v1/admin/configs/major-codes");

        List<ConfigCodeCountResponse> result = sysConfigAdminService.getMajorCodesWithConfig();

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CFG_007", "메이저코드 목록 조회 성공", result)
        );
    }
}
