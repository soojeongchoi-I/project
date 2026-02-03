package com.lgsh.credit.code.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 소분류 코드 VO (Value Object)
 * TB_CMN_CODE_MINOR 테이블과 1:1 매핑
 */
@Getter
@Builder
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class MinorCodeVO {

    /**
     * 대분류 코드 (PK, FK)
     */
    private String majorCode;

    /**
     * 소분류 코드 (PK)
     */
    private String minorCode;

    /**
     * 소분류 코드명
     */
    private String minorCodeNm;

    /**
     * 코드 설명
     */
    private String minorCodeDesc;

    /**
     * 코드값 (시스템 사용)
     */
    private String codeValue;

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
     * 확장속성1
     */
    private String attr1;

    /**
     * 확장속성2
     */
    private String attr2;

    /**
     * 확장속성3
     */
    private String attr3;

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
