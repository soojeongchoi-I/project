package com.lgsh.credit.persongrp.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 관리그룹 VO (Value Object)
 * TB_PERSON_GRP 테이블과 1:1 매핑
 */
@Getter
@Builder
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PersonGrpVO {

    /**
     * 신용평가 대상자 그룹 코드 (PK)
     */
    private String personGrp;

    /**
     * 사용자 ID (PK)
     */
    private String userId;

    /**
     * 소속 원청사 ID (FK)
     */
    private String companyId;

    /**
     * 소속 원청사명 (JOIN)
     */
    private String companyNm;

    /**
     * 신용평가 대상자 그룹명
     */
    private String personGrpNm;

    /**
     * 신용평가 대상자 그룹 영문명
     */
    private String personNmEng;

    /**
     * 사용여부 ('Y'/'N')
     */
    private String useYn;

    /**
     * 등록자 ID
     */
    private String regUserId;

    /**
     * 등록일시
     */
    private LocalDateTime regDt;

    /**
     * 수정자 ID
     */
    private String updUserId;

    /**
     * 수정일시
     */
    private LocalDateTime updDt;
}
