package com.lgsh.global.security.log.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * TB_DATA_AUDIT_LOG 테이블 매핑 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataAuditLogVO {
    private Long auditSeq;              // 감사 SEQ
    private String tableNm;             // 테이블명
    private String recordId;            // 레코드 ID (PK 값)
    private String actionType;          // 작업 유형 (INSERT/UPDATE/DELETE)
    private String beforeData;          // 변경 전 데이터 (JSON)
    private String afterData;           // 변경 후 데이터 (JSON)
    private String changeUserId;        // 변경자 ID
    private LocalDateTime changeDt;     // 변경일시
    private String changeIp;            // 변경자 IP
    private String regUserId;           // 등록자 ID
    private LocalDateTime regDt;        // 등록일시
    private String updUserId;           // 수정자 ID
    private LocalDateTime updDt;        // 수정일시
}
