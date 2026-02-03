package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_USER_LOGIN_HIST (사용자 로그인 이력)
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginHistVO {
    private Long loginSeq;          // 로그인 SEQ (PK)
    private String userId;          // 사용자 ID (FK)
    private LocalDateTime loginDt;  // 로그인 일시
    private String loginIp;         // 접속 IP
    private String loginResult;     // 로그인 결과 (SUCCESS/FAILED)
    private String failReason;      // 실패 사유
    private String userAgent;       // User Agent (브라우저 정보)
    private String sessionId;       // 세션 ID
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
