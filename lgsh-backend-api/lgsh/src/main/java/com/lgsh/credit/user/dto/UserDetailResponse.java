package com.lgsh.credit.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 사용자 상세 정보 응답 DTO
 * 기본정보 + 로그인이력 + 최근메뉴
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {

    // 기본 정보
    private String userId;
    private String userNm;
    private String email;
    private String telNo;
    private String companyId;
    private String companyNm;
    private String roleId;
    private String roleNm;
    private String useYn;
    private String accountLockYn;
    private Integer failLoginCnt;
    private String lastLoginDt;
    private String pwdChangeDt;
    private String pwdExpireDt;
    private String regUserId;
    private String regDt;
    private String updUserId;
    private String updDt;

    // 로그인 이력 (최근 50건)
    private List<UserLoginHistResponse> loginHistory;

    // 최근 사용 메뉴 (최대 5개) - Redis에서 조회
    private List<RecentMenuResponse> recentMenus;

    /**
     * 최근 사용 메뉴 응답 DTO (내부 클래스)
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentMenuResponse {
        private String menuId;
        private String menuNm;
        private String menuPath;
        private String menuIcon;
        private String lastAccessDt;
        private Integer accessCount;
    }
}
