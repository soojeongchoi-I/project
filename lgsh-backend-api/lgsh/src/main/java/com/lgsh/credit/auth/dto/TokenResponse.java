package com.lgsh.credit.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [Auth DTO] JWT 토큰 발급 응답 객체 (Class Ver.)
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor // JSON 역직렬화를 위해 기본 생성자 추가
public class TokenResponse {

    private String grantType;      // Bearer
    private String accessToken;    // 실제 인증 토큰
    private String refreshToken;   // 갱신용 토큰
    private Long accessTokenExpiresIn; // 만료 시간 (밀리초)
}