package com.lgsh.global.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * [Security Filter] JWT 인증 필터
 * - 모든 API 요청마다 토큰을 검사하여 유효하면 인증 정보를 SecurityContext에 저장
 * - [Update] Redis 블랙리스트 확인 로직 추가
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final RedisTemplate<String, String> redisTemplate; // Redis 추가 주입

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // CORS preflight 요청(OPTIONS)은 토큰 검증 없이 통과
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // 1. Request Header에서 토큰 추출
        String token = resolveToken(request);

        // 2. 토큰 유효성 검사
        if (token != null && jwtProvider.validateToken(token)) {
            
            // [NEW] 3. Redis에 해당 토큰이 로그아웃(Blacklist)된 상태인지 확인
            // 키 형식: "BL:" + 토큰
            String isLogout = redisTemplate.opsForValue().get("BL:" + token);

            if (isLogout != null) {
                // 로그아웃된 토큰이면 경고 로그를 찍고 인증 처리를 하지 않음 (-> 401 Error)
                log.warn("[Security] 로그아웃된 토큰으로 접근 시도 차단.");
            } else {
                // 4. 정상 토큰이면 SecurityContext에 인증 정보 저장
                Authentication authentication = jwtProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("[Security] 인증 정보 저장 완료: {}", authentication.getName());
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Request Header에서 "Bearer "를 떼고 순수 토큰만 가져옴
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}