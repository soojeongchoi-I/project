package com.lgsh.credit.message.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 시스템 메시지 VO
 * TB_SYS_MESSAGE 테이블 전체 컬럼 매핑
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysMessageVO {
    private String msgCode;          // 메시지 코드 (PK)
    private String langCode;         // 언어 코드 (PK) - KO, EN
    private String msgType;          // 메시지 유형 (ERROR/SUCCESS/WARNING/INFO)
    private String msgCategory;      // 메시지 카테고리
    private String msgTitle;         // 메시지 제목
    private String msgDesc;          // 메시지 내용
    private String msgParams;        // 파라미터 목록
    private String displayLocation;  // 표시 위치
    private String relatedUrl;       // 관련 URL
    private String useYn;            // 사용여부
    private String regUserId;        // 등록자 ID
    private LocalDateTime regDt;     // 등록일시
    private String updUserId;        // 수정자 ID
    private LocalDateTime updDt;     // 수정일시
}
