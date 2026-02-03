package com.lgsh.credit.user.controller;

import com.lgsh.credit.user.dto.UserCreateRequest;
import com.lgsh.credit.user.service.UserService;
import com.lgsh.global.common.response.ApiResponse;
import com.lgsh.global.security.domain.CustomUserDetails;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * [User Controller] 사용자 관리 API 엔드포인트
 * SP 호출 방식으로 구현
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * [API-USER-CREATE] 신규 사용자 등록 (SP 호출)
     * POST /api/v1/users
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> createUser(
            @Valid @RequestBody UserCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[API] 사용자 등록 요청 수신: {}", request.getUserId());

        String regUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        String createdUserId = userService.createUser(request, regUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_USER_001", "사용자가 성공적으로 등록되었습니다.",
                        Map.of("userId", createdUserId)));
    }

    /**
     * [API-USER-UPDATE] 사용자 정보 수정 (SP 호출)
     * PUT /api/v1/users/{userId}
     */
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> updateUser(
            @PathVariable String userId,
            @RequestBody UserCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[API] 사용자 수정 요청 수신: {}", userId);

        String updUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        userService.updateUser(userId, request, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_002", "사용자 정보가 수정되었습니다.", null)
        );
    }

    /**
     * [API-USER-DELETE] 사용자 삭제 (SP 호출)
     * DELETE /api/v1/users/{userId}
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[API] 사용자 삭제 요청 수신: {}", userId);

        String delUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        userService.deleteUser(userId, delUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_003", "사용자가 삭제되었습니다.", null)
        );
    }

    /**
     * [API-USER-RESET-PWD] 비밀번호 초기화 (SP 호출)
     * PUT /api/v1/users/{userId}/reset-password
     */
    @PutMapping("/{userId}/reset-password")
    public ResponseEntity<ApiResponse<Map<String, String>>> resetPassword(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[API] 비밀번호 초기화 요청 수신: {}", userId);

        String updUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        String tempPassword = userService.resetPassword(userId, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_004", "비밀번호가 초기화되었습니다.",
                        Map.of("tempPassword", tempPassword))
        );
    }

    /**
     * [API-USER-UNLOCK] 계정 잠금 해제 (SP 호출)
     * PUT /api/v1/users/{userId}/unlock
     */
    @PutMapping("/{userId}/unlock")
    public ResponseEntity<ApiResponse<Void>> unlockAccount(
            @PathVariable String userId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[API] 계정 잠금 해제 요청 수신: {}", userId);

        String updUserId = userDetails != null ? userDetails.getUserId() : "SYSTEM";
        userService.unlockAccount(userId, updUserId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_USER_005", "계정 잠금이 해제되었습니다.", null)
        );
    }
}
