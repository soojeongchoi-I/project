package com.lgsh.credit.sysconfig.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 시스템 환경설정 관리 Mapper
 * TB_SYS_CONFIG CRUD - SP 호출 방식 (관리자 API용)
 */
@Mapper
public interface SysConfigAdminMapper {

    /**
     * 환경설정 목록 조회 SP 호출 (특정 마이너코드)
     * SP_SELECT_CONFIG_LIST
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callSelectConfigList(Map<String, Object> params);

    /**
     * 환경설정 전체 목록 조회 SP 호출
     * SP_SELECT_CONFIG_ALL
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callSelectConfigAll(Map<String, Object> params);

    /**
     * 환경설정 단건 조회 SP 호출
     * SP_SELECT_CONFIG_DETAIL
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callSelectConfigDetail(Map<String, Object> params);

    /**
     * 환경설정 등록 SP 호출
     * SP_INSERT_CONFIG
     * @param params 등록 데이터 및 OUT 파라미터
     */
    void callInsertConfig(Map<String, Object> params);

    /**
     * 환경설정 수정 SP 호출
     * SP_UPDATE_CONFIG
     * @param params 수정 데이터 및 OUT 파라미터
     */
    void callUpdateConfig(Map<String, Object> params);

    /**
     * 환경설정 삭제 SP 호출
     * SP_DELETE_CONFIG
     * @param params 삭제 조건 및 OUT 파라미터
     */
    void callDeleteConfig(Map<String, Object> params);

    /**
     * 환경설정이 있는 마이너코드 목록 조회 SP 호출
     * SP_SELECT_MINOR_CODES_WITH_CONFIG
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callSelectMinorCodesWithConfig(Map<String, Object> params);

    /**
     * 환경설정이 있는 메이저코드 목록 조회 SP 호출
     * SP_SELECT_MAJOR_CODES_WITH_CONFIG
     * @param params OUT 파라미터
     */
    void callSelectMajorCodesWithConfig(Map<String, Object> params);
}
