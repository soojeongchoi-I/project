package com.lgsh.credit.code.dto;

import com.lgsh.credit.code.vo.MajorCodeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 대분류 코드 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MajorCodeResponse {

    private String majorCode;
    private String majorCodeNm;
    private String majorCodeDesc;
    private String sysYn;
    private String useYn;
    private Integer sortOrder;
    private Integer childCnt;
    private String regUserId;
    private LocalDateTime regDt;
    private String updUserId;
    private LocalDateTime updDt;

    /**
     * VO를 Response DTO로 변환
     */
    public static MajorCodeResponse from(MajorCodeVO vo) {
        return MajorCodeResponse.builder()
                .majorCode(vo.getMajorCode())
                .majorCodeNm(vo.getMajorCodeNm())
                .majorCodeDesc(vo.getMajorCodeDesc())
                .sysYn(vo.getSysYn())
                .useYn(vo.getUseYn())
                .sortOrder(vo.getSortOrder())
                .childCnt(vo.getChildCnt())
                .regUserId(vo.getRegUserId())
                .regDt(vo.getRegDt())
                .updUserId(vo.getUpdUserId())
                .updDt(vo.getUpdDt())
                .build();
    }
}
