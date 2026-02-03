package com.lgsh.credit.file.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 파일 관리 Mapper
 */
@Mapper
public interface FileMapper {

    /**
     * 파일 목록 조회 (SP 호출)
     */
    void callGetFileList(Map<String, Object> params);

    /**
     * 파일 상세 조회 (SP 호출)
     */
    void callGetFileDetail(Map<String, Object> params);

    /**
     * 파일 업로드 (SP 호출)
     */
    void callUploadFile(Map<String, Object> params);

    /**
     * 파일 정보 수정 (SP 호출)
     */
    void callUpdateFile(Map<String, Object> params);

    /**
     * 파일 삭제 (SP 호출)
     */
    void callDeleteFile(Map<String, Object> params);

    /**
     * 파일 다운로드 - 다운로드 횟수 증가 (SP 호출)
     */
    void callDownloadFile(Map<String, Object> params);

    /**
     * 파일 설정 조회 (SP 호출)
     */
    void callGetFileConfig(Map<String, Object> params);
}
