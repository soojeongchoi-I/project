package com.lgsh.credit.role.dto;

import com.lgsh.credit.role.vo.RoleVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 역할 조회 응답 DTO
 */
@Getter
@Builder
@AllArgsConstructor
public class RoleResponse {

    private String roleId;
    private String roleNm;
    private String roleDesc;
    private Integer roleLevel;
    private String useYn;
    private String regUserId;
    private LocalDateTime regDt;
    private String updUserId;
    private LocalDateTime updDt;

    /**
     * VO를 Response DTO로 변환
     */
    public static RoleResponse from(RoleVO vo) {
        return RoleResponse.builder()
                .roleId(vo.getRoleId())
                .roleNm(vo.getRoleNm())
                .roleDesc(vo.getRoleDesc())
                .roleLevel(vo.getRoleLevel())
                .useYn(vo.getUseYn())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .build();
    }
}
