package com.lgsh.credit.file.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일 업로드 응답 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {

    private String fileId;          // 생성된 파일 ID
    private String fileGrpId;       // 파일 그룹 ID
    private String fileNm;          // 원본 파일명
    private Long fileSize;          // 파일 크기
    private String fileSizeFormatted; // 파일 크기 (포맷팅)
    private String fileExt;         // 파일 확장자
    private String fileCategory;    // 파일 카테고리
    private String fileUrl;         // 파일 접근 URL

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
