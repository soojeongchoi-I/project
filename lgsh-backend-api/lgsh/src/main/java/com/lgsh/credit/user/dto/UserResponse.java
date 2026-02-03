package com.lgsh.credit.user.dto;

import com.lgsh.credit.user.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 사용자 조회 응답 DTO
 * 비밀번호 등 민감 정보는 제외
 */
@Getter
@Builder
@AllArgsConstructor
public class UserResponse {

    private String userId;
    private String userNm;
    private String companyId;
    private String companyNm;
    private String deptNm;
    private String positionNm;
    private String roleId;
    private String roleNm;
    private String email;
    private String telNo;
    private String useYn;
    private String accountLockYn;
    private LocalDateTime lastLoginDt;
    private String regUserId;
    private LocalDateTime regDt;
    private String updUserId;
    private LocalDateTime updDt;

    /**
     * VO를 Response DTO로 변환 (비밀번호 제외)
     */
    public static UserResponse from(UserVO vo) {
        return UserResponse.builder()
                .userId(vo.getUserId())
                .userNm(vo.getUserNm())
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .deptNm(vo.getDeptNm())
                .positionNm(vo.getPositionNm())
                .roleId(vo.getRoleId())
                .roleNm(vo.getRoleNm())
                .email(vo.getEmail())
                .telNo(vo.getTelNo())
                .useYn(vo.getUseYn())
                .accountLockYn(vo.getAccountLockYn())
                .lastLoginDt(vo.getLastLoginDt())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .build();
    }
}
