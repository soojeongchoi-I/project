package com.lgsh.credit.user.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * [도메인] TB_USER 테이블 매핑 객체
 * - MyBatis가 DB 조회 결과를 매핑할 때 사용합니다.
 * - Java 17의 LocalDateTime을 사용하여 날짜를 처리합니다.
 */
@Getter
@Builder
@ToString(exclude = "userPwd") // 보안: 로그 찍을 때 비밀번호는 제외
@NoArgsConstructor(access = AccessLevel.PROTECTED) // MyBatis 리플렉션용 기본 생성자
@AllArgsConstructor
public class UserVO {

    // --- [PK & FK] ---
    private String userId;      // 사용자 ID (PK)
    private String companyId;   // 소속 원청사 ID (FK)
    private String roleId;      // 권한 ID (FK)

    // --- [인증 및 식별 정보] ---
    private String userNm;      // 사용자명 (실명)
    private String userPwd;     // 암호화된 비밀번호 (BCrypt)
    private String email;       // 이메일 (연락처 및 알림용)

    // --- [부가 정보] ---
    private String telNo;       // 전화번호
    private String deptNm;      // 부서명
    private String positionNm;  // 직위명

    // --- [JOIN 정보] ---
    private String companyNm;   // 원청사명 (TB_COMPANY 조인)
    private String roleNm;      // 권한명 (TB_ROLE 조인)

    // --- [상태 관리] ---
    private String useYn;           // 사용 여부 (Y/N)
    private String accountLockYn;   // 계정 잠금 여부 (Y/N)
    private Integer failLoginCnt;   // 로그인 실패 횟수 (기본값 0)

    // --- [날짜 정보 (Java 8+ Time API)] ---
    private LocalDateTime lastLoginDt; // 마지막 로그인 일시
    private LocalDateTime pwdChangeDt; // 비밀번호 변경 일시
    private LocalDateTime pwdExpireDt; // 비밀번호 만료 예정일
    
    // --- [Audit (감사) 정보] ---
    private String regUserId;          // 등록자 ID
    private LocalDateTime regDt;       // 등록 일시
    private String updUserId;          // 수정자 ID
    private LocalDateTime updDt;       // 수정 일시

    // --- [페이징 정보 (SP 조회용)] ---
    private Integer totalCount;        // 전체 건수 (목록 조회 시)
}
/*
 * MyBatis도 리플렉션을 씁니다. (DB 데이터를 자바 객체로 변환할 때)
 * 리플렉션이 작동하려면 "기본 생성자"가 반드시 있어야 합니다.
 * @Builder를 쓰면 기본 생성자가 사라지므로, @NoArgsConstructor로 다시 만들어줘야 합니다.
 * 보안과 안전을 위해 protected로 감춰두는 것이 좋습니다.
*/
