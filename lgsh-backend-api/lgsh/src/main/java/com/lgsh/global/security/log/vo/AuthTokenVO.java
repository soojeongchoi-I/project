package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_AUTH_TOKEN 테이블 매핑 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthTokenVO {
    private String tokenId;         // 토큰 ID (Refresh Token 또는 UUID)
    private String userId;          // 사용자 ID
    private String deviceInfo;      // 기기 정보 (User-Agent 등)
    private LocalDateTime expireDt; // 만료 일시
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
