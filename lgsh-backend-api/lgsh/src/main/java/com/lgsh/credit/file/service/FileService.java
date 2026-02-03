package com.lgsh.credit.file.service;

import com.lgsh.credit.file.dto.*;
import com.lgsh.credit.file.mapper.FileMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 파일 관리 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileMapper fileMapper;

    // 기본 설정값 (환경설정에서 조회 실패 시 사용)
    private static final String DEFAULT_UPLOAD_PATH = "C:/uploads/files";
    private static final long DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final long MAX_FILE_SIZE_LIMIT = 100 * 1024 * 1024; // 100MB (최대값)
    private static final String DEFAULT_ALLOWED_EXTENSIONS = "*";

    /**
     * 파일 목록 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public Map<String, Object> getFileList(String fileCategory, String fileExt, String searchKeyword,
                                            String useYn, int page, int size) {
        log.info("[File] 목록 조회 - category: {}, ext: {}, keyword: {}, useYn: {}, page: {}, size: {}",
                fileCategory, fileExt, searchKeyword, useYn, page, size);

        Map<String, Object> params = new HashMap<>();
        params.put("fileCategory", fileCategory);
        params.put("fileExt", fileExt);
        params.put("searchKeyword", searchKeyword);
        params.put("useYn", useYn);
        params.put("page", page);
        params.put("size", size);

        fileMapper.callGetFileList(params);

        List<FileResponse> content = (List<FileResponse>) params.get("result");
        Number totalCount = (Number) params.get("totalCount");

        Map<String, Object> result = new HashMap<>();
        result.put("content", content != null ? content : List.of());
        result.put("totalCount", totalCount != null ? totalCount.intValue() : 0);

        log.info("[File] 목록 조회 완료 - 조회건수: {}, 총건수: {}",
                content != null ? content.size() : 0, totalCount);
        return result;
    }

    /**
     * 파일 상세 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public FileResponse getFileDetail(String fileId) {
        log.info("[File] 상세 조회 - fileId: {}", fileId);

        Map<String, Object> params = new HashMap<>();
        params.put("fileId", fileId);

        fileMapper.callGetFileDetail(params);

        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        List<FileResponse> resultList = (List<FileResponse>) params.get("result");
        if (resultList == null || resultList.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        return resultList.get(0);
    }

    /**
     * 파일 업로드
     */
    @Transactional
    public FileUploadResponse uploadFile(MultipartFile file, String fileCategory, String description, String userId) {
        log.info("[File] 업로드 시작 - fileName: {}, size: {}, category: {}, userId: {}",
                file.getOriginalFilename(), file.getSize(), fileCategory, userId);

        // 1. 파일 검증
        validateFile(file);

        // 2. 환경설정에서 저장 경로 조회
        String uploadBasePath = getConfigValue("upload.base.path", DEFAULT_UPLOAD_PATH);

        // 3. 저장 경로 생성 (년/월/일)
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Path uploadPath = Paths.get(uploadBasePath, datePath);

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            log.error("[File] 저장 경로 생성 실패: {}", uploadPath, e);
            throw new BusinessException(ErrorCode.FILE_PATH_ERROR);
        }

        // 4. 파일 정보 추출
        String originalFilename = file.getOriginalFilename();
        String fileExt = getFileExtension(originalFilename);
        String mimeType = file.getContentType();
        long fileSize = file.getSize();

        // 5. 저장 파일명 생성 (UUID)
        String savedFileName = UUID.randomUUID().toString() + "." + fileExt;
        Path filePath = uploadPath.resolve(savedFileName);

        // 6. 파일 저장
        try {
            file.transferTo(filePath.toFile());
            log.info("[File] 파일 저장 완료: {}", filePath);
        } catch (IOException e) {
            log.error("[File] 파일 저장 실패: {}", filePath, e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        // 7. DB 등록 (SP 호출)
        Map<String, Object> params = new HashMap<>();
        params.put("fileNm", originalFilename);
        params.put("filePath", filePath.toString());
        params.put("fileSize", fileSize);
        params.put("fileExt", fileExt);
        params.put("mimeType", mimeType);
        params.put("fileCategory", fileCategory);
        params.put("description", description);
        params.put("userId", userId);

        fileMapper.callUploadFile(params);

        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            // DB 등록 실패 시 파일 삭제
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException ignored) {}
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        String fileId = (String) params.get("fileId");
        String fileGrpId = (String) params.get("fileGrpId");

        log.info("[File] 업로드 완료 - fileId: {}, fileGrpId: {}", fileId, fileGrpId);

        return FileUploadResponse.builder()
                .fileId(fileId)
                .fileGrpId(fileGrpId)
                .fileNm(originalFilename)
                .fileSize(fileSize)
                .fileExt(fileExt)
                .fileCategory(fileCategory)
                .fileUrl("/api/v1/admin/files/download/" + fileId)
                .build();
    }

    /**
     * 파일 정보 수정
     */
    @Transactional
    public void updateFile(String fileId, FileRequest request, String userId) {
        log.info("[File] 수정 - fileId: {}, userId: {}", fileId, userId);

        Map<String, Object> params = new HashMap<>();
        params.put("fileId", fileId);
        params.put("fileNm", request.getFileNm());
        params.put("fileCategory", request.getFileCategory());
        params.put("description", request.getDescription());
        params.put("useYn", request.getUseYn());
        params.put("userId", userId);

        fileMapper.callUpdateFile(params);

        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            if (resultCode != null && resultCode.intValue() == -1) {
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.FILE_UPDATE_FAILED);
        }

        log.info("[File] 수정 완료 - fileId: {}", fileId);
    }

    /**
     * 파일 삭제 (논리 삭제)
     */
    @Transactional
    public void deleteFile(String fileId, String userId) {
        log.info("[File] 삭제 - fileId: {}, userId: {}", fileId, userId);

        Map<String, Object> params = new HashMap<>();
        params.put("fileId", fileId);
        params.put("userId", userId);

        fileMapper.callDeleteFile(params);

        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            if (resultCode != null && resultCode.intValue() == -1) {
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.FILE_DELETE_FAILED);
        }

        // 물리적 파일 삭제는 선택사항 (주석 처리)
        // String filePath = (String) params.get("filePath");
        // if (filePath != null) {
        //     try {
        //         Files.deleteIfExists(Paths.get(filePath));
        //     } catch (IOException e) {
        //         log.warn("[File] 물리적 파일 삭제 실패: {}", filePath, e);
        //     }
        // }

        log.info("[File] 삭제 완료 - fileId: {}", fileId);
    }

    /**
     * 파일 다운로드 정보 조회 (다운로드 횟수 증가)
     */
    @Transactional
    @SuppressWarnings("unchecked")
    public FileResponse getDownloadFile(String fileId) {
        log.info("[File] 다운로드 - fileId: {}", fileId);

        Map<String, Object> params = new HashMap<>();
        params.put("fileId", fileId);

        fileMapper.callDownloadFile(params);

        Number resultCode = (Number) params.get("resultCode");
        if (resultCode == null || resultCode.intValue() != 1) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        List<FileResponse> resultList = (List<FileResponse>) params.get("result");
        if (resultList == null || resultList.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        return resultList.get(0);
    }

    /**
     * 파일 설정 조회
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<FileConfigResponse> getFileConfigs() {
        Map<String, Object> params = new HashMap<>();
        params.put("configKey", null);

        fileMapper.callGetFileConfig(params);

        List<FileConfigResponse> result = (List<FileConfigResponse>) params.get("result");
        return result != null ? result : List.of();
    }

    /**
     * 파일 검증
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        // 파일 크기 검증
        long maxSize = getMaxFileSize();
        if (file.getSize() > maxSize) {
            log.warn("[File] 파일 크기 초과 - size: {}, maxSize: {}", file.getSize(), maxSize);
            throw new BusinessException(ErrorCode.FILE_SIZE_EXCEEDED);
        }

        // 확장자 검증
        String allowedExtensions = getConfigValue("upload.allowed.extensions", DEFAULT_ALLOWED_EXTENSIONS);
        if (!"*".equals(allowedExtensions)) {
            String fileExt = getFileExtension(file.getOriginalFilename()).toLowerCase();
            List<String> allowedList = Arrays.asList(allowedExtensions.toLowerCase().split(","));
            if (!allowedList.contains(fileExt)) {
                log.warn("[File] 허용되지 않는 확장자 - ext: {}, allowed: {}", fileExt, allowedExtensions);
                throw new BusinessException(ErrorCode.FILE_EXTENSION_NOT_ALLOWED);
            }
        }
    }

    /**
     * 파일 확장자 추출
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 환경설정 값 조회
     */
    @SuppressWarnings("unchecked")
    private String getConfigValue(String configKey, String defaultValue) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("configKey", configKey);

            fileMapper.callGetFileConfig(params);

            List<FileConfigResponse> result = (List<FileConfigResponse>) params.get("result");
            if (result != null && !result.isEmpty()) {
                return result.get(0).getConfigValue();
            }
        } catch (Exception e) {
            log.warn("[File] 환경설정 조회 실패 - key: {}, using default: {}", configKey, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 최대 파일 크기 조회
     */
    private long getMaxFileSize() {
        String maxSizeStr = getConfigValue("upload.max.size", String.valueOf(DEFAULT_MAX_FILE_SIZE));
        try {
            long maxSize = Long.parseLong(maxSizeStr);
            // 최대값 제한
            return Math.min(maxSize, MAX_FILE_SIZE_LIMIT);
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_FILE_SIZE;
        }
    }
}
