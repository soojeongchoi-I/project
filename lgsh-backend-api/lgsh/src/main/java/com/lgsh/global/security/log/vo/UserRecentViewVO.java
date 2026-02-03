package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_USER_RECENT_VIEW 테이블 매핑 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRecentViewVO {
    private String userId;          // 사용자 ID (PK)
    private String viewType;        // 조회 유형 (PERSON/COMPANY/NOTICE) (PK)
    private String targetKey;       // 대상 키 (조회 대상의 PK 값) (PK)
    private String targetNm;        // 대상 명칭 (화면 표시용)
    private LocalDateTime viewDt;   // 조회 일시
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
