package com.lgsh.credit.file.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 파일 관리 VO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileVO {

    private String fileId;          // 파일 ID
    private String fileGrpId;       // 파일 그룹 ID
    private String fileNm;          // 원본 파일명
    private String filePath;        // 저장 경로
    private Long fileSize;          // 파일 크기 (bytes)
    private String fileExt;         // 파일 확장자
    private String mimeType;        // MIME 타입
    private String fileCategory;    // 파일 카테고리
    private String description;     // 파일 설명
    private Integer downloadCnt;    // 다운로드 횟수
    private String useYn;           // 사용여부
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
}
