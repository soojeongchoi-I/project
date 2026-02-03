package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_SYS_ACCESS_LOG 테이블 매핑 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessLogVO {
    private Long logSeq;            // 로그 SEQ
    private String userId;          // 사용자 ID
    private LocalDateTime accessDt; // 접속일시
    private String accessIp;        // 접속 IP
    private String requestUrl;      // 요청 URL
    private String requestMethod;   // 요청 메소드 (GET/POST/PUT/DELETE)
    private Integer responseStatus; // 응답 상태코드
    private Long processingTime;    // 처리 시간 (밀리초)
    private String userAgent;       // User Agent
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
