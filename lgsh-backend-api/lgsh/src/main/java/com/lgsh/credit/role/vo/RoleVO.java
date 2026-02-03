package com.lgsh.credit.role.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * [도메인] TB_SYS_ROLE 테이블 매핑 객체
 */
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class RoleVO {

    private String roleId;          // 역할 ID (PK)
    private String roleNm;          // 역할명
    private String roleDesc;        // 역할 설명
    private Integer roleLevel;      // 역할 레벨 (숫자 작을수록 높은 권한)
    private String useYn;           // 사용 여부 (Y/N)

    // Audit 정보
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록 일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정 일시
}
