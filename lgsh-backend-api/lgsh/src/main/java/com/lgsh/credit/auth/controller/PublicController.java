package com.lgsh.credit.auth.controller;

import com.lgsh.credit.code.service.CommonCodeService;
import com.lgsh.credit.company.service.CompanyService;
import com.lgsh.credit.user.dto.UserCreateRequest;
import com.lgsh.credit.user.service.UserService;
import com.lgsh.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * [Public] 인증 없이 접근 가능한 공개 API
 * - 회원가입
 * - 원청사 목록 조회
 * - 역할(공통코드) 목록 조회
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicController {

    private final CompanyService companyService;
    private final CommonCodeService commonCodeService;
    private final UserService userService;

    /**
     * 원청사 목록 조회 (사용여부 Y만)
     */
    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<?>> getCompanies() {
        log.info("[Public] 원청사 목록 조회");
        var companies = companyService.getActiveCompanies();
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    /**
     * 공통코드 목록 조회 (majorCode 기준, 사용여부 Y만)
     */
    @GetMapping("/codes/{majorCode}")
    public ResponseEntity<ApiResponse<?>> getCodesByMajorCode(@PathVariable String majorCode) {
        log.info("[Public] 공통코드 조회 - majorCode: {}", majorCode);
        var codes = commonCodeService.getActiveMinorCodes(majorCode);
        return ResponseEntity.ok(ApiResponse.success(codes));
    }

    /**
     * 회원가입 (관리자 승인 필요)
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody UserCreateRequest request) {
        log.info("[Public] 회원가입 요청 - userId: {}", request.getUserId());

        // 사용여부 N으로 강제 설정 (관리자 승인 전까지 비활성)
        String userId = userService.createUser(request, "SYSTEM");

        return ResponseEntity.ok(ApiResponse.success("회원가입이 완료되었습니다. 관리자 승인 후 로그인이 가능합니다."));
    }
}
