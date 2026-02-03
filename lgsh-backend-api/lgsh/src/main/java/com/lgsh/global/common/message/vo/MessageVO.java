package com.lgsh.global.common.message.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [Message VO] TB_SYS_MESSAGE 테이블 VO
 */
@Getter
@NoArgsConstructor
public class MessageVO {
    private String msgCode;      // 메시지 코드
    private String langCode;     // 언어 코드 (KO, EN 등)
    private String msgType;      // 메시지 유형 (INFO/WARNING/ERROR/SUCCESS)
    private String msgCategory;  // 메시지 카테고리
    private String msgTitle;     // 메시지 제목
    private String msgDesc;      // 메시지 내용
    private String msgParams;    // 파라미터 목록
    private String useYn;        // 사용여부
}
