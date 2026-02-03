package com.lgsh.credit.file.controller;

import com.lgsh.credit.file.dto.*;
import com.lgsh.credit.file.service.FileService;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 파일 관리 Controller
 * REST API 엔드포인트: /api/v1/admin/files
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 파일 목록 조회
     * GET /api/v1/admin/files?fileCategory={}&fileExt={}&searchKeyword={}&useYn={}&page={}&size={}
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFileList(
            @RequestParam(required = false) String fileCategory,
            @RequestParam(required = false) String fileExt,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) String useYn,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size
    ) {
        log.info("[API] GET /api/v1/admin/files - category: {}, ext: {}, keyword: {}, useYn: {}, page: {}, size: {}",
                fileCategory, fileExt, searchKeyword, useYn, page, size);

        Map<String, Object> result = fileService.getFileList(fileCategory, fileExt, searchKeyword, useYn, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_FILE_001", "파일 목록 조회 성공", result)
        );
    }

    /**
     * 파일 상세 조회
     * GET /api/v1/admin/files/{fileId}
     */
    @GetMapping("/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> getFileDetail(@PathVariable String fileId) {
        log.info("[API] GET /api/v1/admin/files/{}", fileId);

        FileResponse response = fileService.getFileDetail(fileId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_FILE_001", "파일 조회 성공", response)
        );
    }

    /**
     * 파일 업로드
     * POST /api/v1/admin/files/upload
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "DOCUMENT") String fileCategory,
            @RequestParam(required = false) String description,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/admin/files/upload - fileName: {}, category: {}",
                file.getOriginalFilename(), fileCategory);

        String userId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        FileUploadResponse response = fileService.uploadFile(file, fileCategory, description, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_FILE_002", "파일 업로드 성공", response));
    }

    /**
     * 다중 파일 업로드
     * POST /api/v1/admin/files/upload-multiple
     */
    @PostMapping("/upload-multiple")
    public ResponseEntity<ApiResponse<List<FileUploadResponse>>> uploadMultipleFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false, defaultValue = "DOCUMENT") String fileCategory,
            @RequestParam(required = false) String description,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] POST /api/v1/admin/files/upload-multiple - fileCount: {}, category: {}",
                files.length, fileCategory);

        String userId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        List<FileUploadResponse> responses = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                FileUploadResponse response = fileService.uploadFile(file, fileCategory, description, userId);
                responses.add(response);
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("SUC_FILE_002", files.length + "개 파일 업로드 성공", responses));
    }

    /**
     * 파일 정보 수정
     * PUT /api/v1/admin/files/{fileId}
     */
    @PutMapping("/{fileId}")
    public ResponseEntity<ApiResponse<Void>> updateFile(
            @PathVariable String fileId,
            @Valid @RequestBody FileRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] PUT /api/v1/admin/files/{}", fileId);

        String userId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        fileService.updateFile(fileId, request, userId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_FILE_005", "파일 정보 수정 성공")
        );
    }

    /**
     * 파일 삭제
     * DELETE /api/v1/admin/files/{fileId}
     */
    @DeleteMapping("/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable String fileId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("[API] DELETE /api/v1/admin/files/{}", fileId);

        String userId = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        fileService.deleteFile(fileId, userId);

        return ResponseEntity.ok(
                ApiResponse.success("SUC_FILE_004", "파일 삭제 성공")
        );
    }

    /**
     * 파일 다운로드
     * GET /api/v1/admin/files/download/{fileId}
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileId) {
        log.info("[API] GET /api/v1/admin/files/download/{}", fileId);

        // 파일 정보 조회 (다운로드 횟수 증가)
        FileResponse fileInfo = fileService.getDownloadFile(fileId);

        // 파일 존재 확인
        File file = new File(fileInfo.getFilePath());
        if (!file.exists()) {
            log.error("[File] 물리적 파일 없음 - path: {}", fileInfo.getFilePath());
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        Resource resource = new FileSystemResource(file);

        // 파일명 인코딩 (한글 파일명 지원)
        String encodedFileName;
        try {
            encodedFileName = URLEncoder.encode(fileInfo.getFileNm(), StandardCharsets.UTF_8.toString())
                    .replaceAll("\\+", "%20");
        } catch (UnsupportedEncodingException e) {
            encodedFileName = fileInfo.getFileNm();
        }

        // Content-Type 설정
        String contentType = fileInfo.getMimeType();
        if (contentType == null || contentType.isEmpty()) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName)
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.length()))
                .body(resource);
    }

    /**
     * 파일 설정 조회
     * GET /api/v1/admin/files/config
     */
    @GetMapping("/config")
    public ResponseEntity<ApiResponse<List<FileConfigResponse>>> getFileConfigs() {
        log.info("[API] GET /api/v1/admin/files/config");

        List<FileConfigResponse> configs = fileService.getFileConfigs();

        return ResponseEntity.ok(
                ApiResponse.success("SUC_FILE_001", "파일 설정 조회 성공", configs)
        );
    }
}
