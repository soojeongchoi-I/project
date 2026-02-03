package com.lgsh.credit.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 모델 변경 이력 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelChangeHistVO {

    private Long changeSeq;             // 변경 SEQ
    private String modelId;             // 모델 ID
    private String changeType;          // 변경 유형
    private String changeTypeNm;        // 변경 유형명
    private String changeReason;        // 변경 사유
    private String beforeStatus;        // 변경 전 상태
    private String afterStatus;         // 변경 후 상태
    private String changeUserId;        // 변경자 ID
    private LocalDateTime changeDt;     // 변경일시

    // 공통 필드
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
    private String updUserId;           // 수정자 ID
    private LocalDateTime updDt;        // 수정일시
}
