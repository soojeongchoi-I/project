package com.lgsh.credit.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 사용자 로그인 이력 응답 DTO
 * TB_USER_LOGIN_HIST 테이블 매핑
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginHistResponse {

    private Long loginSeq;         // 로그인 SEQ (PK)
    private String userId;         // 사용자 ID
    private String loginDt;        // 로그인 일시
    private String loginIp;        // 접속 IP
    private String loginResult;    // 로그인 결과 (SUCCESS/FAILED)
    private String failReason;     // 실패 사유
    private String userAgent;      // User-Agent (브라우저 정보)
    private String sessionId;      // 세션 ID
}
