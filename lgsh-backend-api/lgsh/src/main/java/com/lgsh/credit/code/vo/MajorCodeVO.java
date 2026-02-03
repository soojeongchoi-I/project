package com.lgsh.credit.code.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 대분류 코드 VO (Value Object)
 * TB_CMN_CODE_MAJOR 테이블과 1:1 매핑
 */
@Getter
@Builder
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class MajorCodeVO {

    /**
     * 대분류 코드 (PK)
     */
    private String majorCode;

    /**
     * 대분류 코드명
     */
    private String majorCodeNm;

    /**
     * 코드 설명
     */
    private String majorCodeDesc;

    /**
     * 시스템코드여부 ('Y'/'N')
     */
    private String sysYn;

    /**
     * 사용여부 ('Y'/'N')
     */
    private String useYn;

    /**
     * 정렬순서
     */
    private Integer sortOrder;

    /**
     * 하위 코드 개수 (JOIN)
     */
    private Integer childCnt;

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
