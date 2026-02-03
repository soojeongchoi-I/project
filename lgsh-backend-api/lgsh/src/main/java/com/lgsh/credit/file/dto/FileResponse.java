package com.lgsh.credit.file.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 파일 응답 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {

    private String fileId;          // 파일 ID
    private String fileGrpId;       // 파일 그룹 ID
    private String fileNm;          // 원본 파일명
    private String filePath;        // 저장 경로
    private Long fileSize;          // 파일 크기 (bytes)
    private String fileSizeFormatted; // 파일 크기 (포맷팅)
    private String fileExt;         // 파일 확장자
    private String mimeType;        // MIME 타입
    private String fileCategory;    // 파일 카테고리
    private String fileCategoryNm;  // 파일 카테고리명
    private String description;     // 파일 설명
    private Integer downloadCnt;    // 다운로드 횟수
    private String useYn;           // 사용여부
    private String regUserId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String updUserId;       // 수정자 ID
    private LocalDateTime updDt;    // 수정일시
    private Integer totalCount;     // 총 건수 (페이징용)

    /**
     * 파일 크기 포맷팅
     */
    public String getFileSizeFormatted() {
        if (fileSize == null) return "0 B";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }
}
