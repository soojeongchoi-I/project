package com.lgsh.credit.file.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 파일 등록/수정 요청 DTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileRequest {

    private String fileId;          // 파일 ID (수정 시)

    @Size(max = 200, message = "파일명은 200자 이내로 입력하세요")
    private String fileNm;          // 파일명

    @Size(max = 20, message = "카테고리 코드는 20자 이내입니다")
    private String fileCategory;    // 파일 카테고리 (DOCUMENT/IMAGE/DATA/REPORT)

    @Size(max = 500, message = "설명은 500자 이내로 입력하세요")
    private String description;     // 파일 설명

    private String useYn;           // 사용여부
}
