package com.lgsh.credit.message.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 메시지 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {

    private String msgCode;          // 메시지 코드
    private String langCode;         // 언어 코드
    private String msgType;          // 메시지 유형 (ERROR/SUCCESS/WARNING/INFO)
    private String msgCategory;      // 메시지 카테고리
    private String msgTitle;         // 메시지 제목
    private String msgDesc;          // 메시지 내용
    private String msgParams;        // 파라미터 목록
    private String displayLocation;  // 표시 위치
    private String relatedUrl;       // 관련 URL
    private String useYn;            // 사용여부
    private String regUserId;        // 등록자 ID
    private String regDt;            // 등록일시
    private String updUserId;        // 수정자 ID
    private String updDt;            // 수정일시
}
