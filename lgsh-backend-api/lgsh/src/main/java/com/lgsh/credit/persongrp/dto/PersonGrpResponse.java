package com.lgsh.credit.persongrp.dto;

import com.lgsh.credit.persongrp.vo.PersonGrpVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 관리그룹 조회 응답 DTO
 */
@Getter
@Builder
@AllArgsConstructor
public class PersonGrpResponse {

    private String personGrp;
    private String userId;
    private String companyId;
    private String companyNm;
    private String personGrpNm;
    private String personNmEng;
    private String useYn;
    private String regUserId;
    private LocalDateTime regDt;
    private String updUserId;
    private LocalDateTime updDt;

    /**
     * VO를 Response DTO로 변환
     */
    public static PersonGrpResponse from(PersonGrpVO vo) {
        return PersonGrpResponse.builder()
                .personGrp(vo.getPersonGrp())
                .userId(vo.getUserId())
                .companyId(vo.getCompanyId())
                .companyNm(vo.getCompanyNm())
                .personGrpNm(vo.getPersonGrpNm())
                .personNmEng(vo.getPersonNmEng())
                .useYn(vo.getUseYn())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .build();
    }
}
