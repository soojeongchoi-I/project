package com.lgsh.credit.code.controller;

import com.lgsh.credit.code.dto.MajorCodeRequest;
import com.lgsh.credit.code.dto.MajorCodeResponse;
import com.lgsh.credit.code.dto.MinorCodeRequest;
import com.lgsh.credit.code.dto.MinorCodeResponse;
import com.lgsh.credit.code.service.CommonCodeService;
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
 * 공통코드 Controller
 * REST API 엔드포인트: /api/v1/codes
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/codes")
@RequiredArgsConstructor
public class CommonCodeController {

    private final CommonCodeService commonCodeService;

    // ==================== MAJOR CODE ====================

    /**
     * 대분류 코드 목록 조회
     * GET /api/v1/codes/majors?majorCode={majorCode}&majorCodeNm={majorCodeNm}&useYn={useYn}&page={page}&size={size}
     */
    @GetMapping("/majors")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMajorCodeList(
            @RequestParam(required = false) String majorCode,
            @RequestParam(required = false) String majorCodeNm,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/codes/majors - majorCode: {}, majorCodeNm: {}, useYn: {}, page: {}, size: {}",
                majorCode, majorCodeNm, useYn, page, size);

        Map<String, Object> result = commonCodeService.getMajorCodeList(
                majorCode, majorCodeNm, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_001", "대분류 코드 목록 조회 성공", result)
        );
    }

    /**
     * 대분류 코드 단건 조회
     * GET /api/v1/codes/majors/{majorCode}
     */
    @GetMapping("/majors/{majorCode}")
    public ResponseEntity<ApiResponse<MajorCodeResponse>> getMajorCode(
            @PathVariable String majorCode
    ) {
        log.info("[API] GET /api/v1/codes/majors/{}", majorCode);

        MajorCodeResponse response = commonCodeService.getMajorCode(majorCode);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_002", "대분류 코드 조회 성공", response)
        );
    }

    /**
     * 대분류 코드 등록
     * POST /api/v1/codes/majors
     */
    @PostMapping("/majors")
    public ResponseEntity<ApiResponse<Void>> createMajorCode(
            @Valid @RequestBody MajorCodeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/codes/majors - majorCode: {}", request.getMajorCode());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.createMajorCode(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_CODE_003", "대분류 코드 등록 성공"));
    }

    /**
     * 대분류 코드 수정
     * PUT /api/v1/codes/majors/{majorCode}
     */
    @PutMapping("/majors/{majorCode}")
    public ResponseEntity<ApiResponse<Void>> updateMajorCode(
            @PathVariable String majorCode,
            @Valid @RequestBody MajorCodeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/codes/majors/{}", majorCode);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.updateMajorCode(majorCode, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_004", "대분류 코드 수정 성공")
        );
    }

    /**
     * 대분류 코드 삭제
     * DELETE /api/v1/codes/majors/{majorCode}
     */
    @DeleteMapping("/majors/{majorCode}")
    public ResponseEntity<ApiResponse<Void>> deleteMajorCode(
            @PathVariable String majorCode,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/codes/majors/{}", majorCode);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.deleteMajorCode(majorCode, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_005", "대분류 코드 삭제 성공")
        );
    }

    // ==================== MINOR CODE ====================

    /**
     * 소분류 코드 목록 조회 (대분류 코드별)
     * GET /api/v1/codes/minors?majorCode={majorCode}&minorCode={minorCode}&minorCodeNm={minorCodeNm}&useYn={useYn}&page={page}&size={size}
     */
    @GetMapping("/minors")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMinorCodeList(
            @RequestParam(required = false) String majorCode,
            @RequestParam(required = false) String minorCode,
            @RequestParam(required = false) String minorCodeNm,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "100") int size
    ) {
        log.info("[API] GET /api/v1/codes/minors - majorCode: {}, minorCode: {}, minorCodeNm: {}, useYn: {}, page: {}, size: {}",
                majorCode, minorCode, minorCodeNm, useYn, page, size);

        Map<String, Object> result = commonCodeService.getMinorCodeList(
                majorCode, minorCode, minorCodeNm, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_011", "소분류 코드 목록 조회 성공", result)
        );
    }

    /**
     * 소분류 코드 단건 조회
     * GET /api/v1/codes/minors/{majorCode}/{minorCode}
     */
    @GetMapping("/minors/{majorCode}/{minorCode}")
    public ResponseEntity<ApiResponse<MinorCodeResponse>> getMinorCode(
            @PathVariable String majorCode,
            @PathVariable String minorCode
    ) {
        log.info("[API] GET /api/v1/codes/minors/{}/{}", majorCode, minorCode);

        MinorCodeResponse response = commonCodeService.getMinorCode(majorCode, minorCode);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_012", "소분류 코드 조회 성공", response)
        );
    }

    /**
     * 소분류 코드 등록
     * POST /api/v1/codes/minors
     */
    @PostMapping("/minors")
    public ResponseEntity<ApiResponse<Void>> createMinorCode(
            @Valid @RequestBody MinorCodeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/codes/minors - majorCode: {}, minorCode: {}",
                request.getMajorCode(), request.getMinorCode());

        String regUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.createMinorCode(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_CODE_013", "소분류 코드 등록 성공"));
    }

    /**
     * 소분류 코드 수정
     * PUT /api/v1/codes/minors/{majorCode}/{minorCode}
     */
    @PutMapping("/minors/{majorCode}/{minorCode}")
    public ResponseEntity<ApiResponse<Void>> updateMinorCode(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @Valid @RequestBody MinorCodeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/codes/minors/{}/{}", majorCode, minorCode);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.updateMinorCode(majorCode, minorCode, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_014", "소분류 코드 수정 성공")
        );
    }

    /**
     * 소분류 코드 삭제
     * DELETE /api/v1/codes/minors/{majorCode}/{minorCode}
     */
    @DeleteMapping("/minors/{majorCode}/{minorCode}")
    public ResponseEntity<ApiResponse<Void>> deleteMinorCode(
            @PathVariable String majorCode,
            @PathVariable String minorCode,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/codes/minors/{}/{}", majorCode, minorCode);

        String updUserId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        commonCodeService.deleteMinorCode(majorCode, minorCode, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_015", "소분류 코드 삭제 성공")
        );
    }

    // ==================== 공통 조회 (캐시/조회용) ====================

    /**
     * 공통코드 조회 (majorCode로 minorCode 목록 조회)
     * GET /api/v1/codes/{majorCode}
     */
    @GetMapping("/{majorCode}")
    public ResponseEntity<ApiResponse<List<MinorCodeResponse>>> getCodeListByMajorCode(
            @PathVariable String majorCode
    ) {
        log.info("[API] GET /api/v1/codes/{}", majorCode);

        List<MinorCodeResponse> list = commonCodeService.getCodeListByMajorCode(majorCode);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_CODE_021", "공통코드 조회 성공", list)
        );
    }
}
