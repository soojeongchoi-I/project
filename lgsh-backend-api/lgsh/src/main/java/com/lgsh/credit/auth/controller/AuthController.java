package com.lgsh.credit.auth.controller;

import com.lgsh.credit.auth.dto.LoginRequest;
import com.lgsh.credit.auth.dto.LoginResponse;
import com.lgsh.credit.auth.dto.TokenResponse;
import com.lgsh.credit.auth.service.AuthService;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails; // User 대신 더 범용적인 인터페이스 사용
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * [API-AUTH-LOGIN] 로그인
     * - 아이디/비밀번호 검증 후 Access/Refresh Token 발급
     * - 사용자 정보 (companyId, roleId 등) 함께 반환
     * - Refresh Token은 Redis에 저장됨
     * - 접속 로그 및 인증 토큰 기록
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        LoginResponse loginResponse = authService.login(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.success("SUC_AUTH_001", "로그인 성공", loginResponse));
    }

    /**
     * [API-AUTH-LOGOUT] 로그아웃
     * - Header의 Access Token을 Blacklist에 등록 (남은 유효시간만큼)
     * - Redis의 Refresh Token 삭제
     * - 접속 로그 기록 및 인증 토큰 삭제
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String accessToken, // 헤더 필수
            @AuthenticationPrincipal UserDetails user, // SecurityContext에서 유저 정보 주입
            HttpServletRequest httpRequest
    ) {
        // [안전장치 1] 헤더 형식이 올바른지 검증 ("Bearer "로 시작하는지)
        // 이 체크가 없으면 substring(7) 할 때 에러(StringIndexOutOfBounds)가 날 수 있음
        if (!StringUtils.hasText(accessToken) || !accessToken.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // [안전장치 2] 유저 정보가 정상적으로 로드되었는지 검증
        // 토큰이 위조되었거나 만료되어 필터에서 인증 객체를 못 만들었을 경우 user는 null이 됨
        // 이 체크가 없으면 user.getUsername() 할 때 에러(NullPointer)가 날 수 있음
        if (user == null) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // "Bearer " 접두사(7글자) 제거하여 순수 토큰 추출
        String token = accessToken.substring(7);

        // 로그아웃 서비스 로직 호출
        authService.logout(token, user.getUsername(), httpRequest);

        return ResponseEntity.ok(ApiResponse.success("SUC_AUTH_002", "로그아웃 되었습니다."));
    }

    /**
     * [API-AUTH-REFRESH] 토큰 갱신
     * - 만료된 Access Token 대신 Refresh Token을 사용하여 재발급
     * - Redis에 저장된 RT와 비교 및 DB 유저 정보 재검증 수행
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@RequestBody TokenResponse request) {
        // Request Body에서 refreshToken 필드만 사용
        TokenResponse tokenResponse = authService.reissue(request.getRefreshToken());
        
        return ResponseEntity.ok(ApiResponse.success("SUC_AUTH_003", "토큰 갱신 성공", tokenResponse));
    }
}