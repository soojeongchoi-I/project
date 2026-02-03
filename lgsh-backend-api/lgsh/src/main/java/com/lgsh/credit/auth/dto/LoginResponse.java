package com.lgsh.credit.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [Auth DTO] 로그인 응답 객체
 * - 토큰 정보와 사용자 정보를 함께 반환
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String grantType;      // Bearer
    private String accessToken;    // 실제 인증 토큰
    private String refreshToken;   // 갱신용 토큰
    private Long accessTokenExpiresIn; // 만료 시간 (밀리초)
    private UserInfoDto user;      // 사용자 정보
    private ContractWarningDto contractWarning; // 계약 만료 경고 정보

    /**
     * 사용자 정보 DTO (내부 클래스)
     */
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserInfoDto {
        private String userId;      // 사용자 ID
        private String userNm;      // 사용자명
        private String email;       // 이메일
        private String roleId;      // 권한 ID
        private String roleNm;      // 권한명
        private String companyId;   // 원청사 ID
        private String companyNm;   // 원청사명
    }

    /**
     * 계약 만료 경고 DTO (내부 클래스)
     */
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContractWarningDto {
        private boolean showWarning;    // 경고 표시 여부
        private Integer daysUntilExpiry; // 만료까지 남은 일수
        private String contractEndDt;   // 계약 종료일 (YYYY-MM-DD)
        private String message;         // 경고 메시지
    }
}
