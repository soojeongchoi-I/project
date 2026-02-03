package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_USER_PWD_HIST 테이블 매핑 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPwdHistVO {
    private Long histSeq;           // 이력 SEQ
    private String userId;          // 사용자 ID
    private String pwdHash;         // 비밀번호 해시 (변경 전 비밀번호)
    private String changeReason;    // 변경 사유 (EXPIRE/RESET/SELF)
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
