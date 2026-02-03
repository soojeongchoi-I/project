package com.lgsh.credit.code.dto;

import com.lgsh.credit.code.vo.MinorCodeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 소분류 코드 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MinorCodeResponse {

    private String majorCode;
    private String minorCode;
    private String minorCodeNm;
    private String minorCodeDesc;
    private String codeValue;
    private String sysYn;
    private String useYn;
    private Integer sortOrder;
    private String attr1;
    private String attr2;
    private String attr3;
    private String regUserId;
    private LocalDateTime regDt;
    private String updUserId;
    private LocalDateTime updDt;

    /**
     * VO를 Response DTO로 변환
     */
    public static MinorCodeResponse from(MinorCodeVO vo) {
        return MinorCodeResponse.builder()
                .majorCode(vo.getMajorCode())
                .minorCode(vo.getMinorCode())
                .minorCodeNm(vo.getMinorCodeNm())
                .minorCodeDesc(vo.getMinorCodeDesc())
                .codeValue(vo.getCodeValue())
                .sysYn(vo.getSysYn())
                .useYn(vo.getUseYn())
                .sortOrder(vo.getSortOrder())
                .attr1(vo.getAttr1())
                .attr2(vo.getAttr2())
                .attr3(vo.getAttr3())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .build();
    }
}
