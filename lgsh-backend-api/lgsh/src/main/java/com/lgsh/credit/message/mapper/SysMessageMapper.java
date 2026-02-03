package com.lgsh.credit.message.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 시스템 메시지 관리 Mapper
 * TB_SYS_MESSAGE CRUD - SP 호출 방식
 */
@Mapper
public interface SysMessageMapper {

    /**
     * 메시지 목록 조회 SP 호출
     * SP_SYS_MESSAGE_GET_LIST
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callGetMessageList(Map<String, Object> params);

    /**
     * 메시지 상세 조회 SP 호출
     * SP_SYS_MESSAGE_GET_DETAIL
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callGetMessageDetail(Map<String, Object> params);

    /**
     * 메시지 등록 SP 호출
     * SP_SYS_MESSAGE_INSERT
     * @param params 등록 데이터 및 OUT 파라미터
     */
    void callInsertMessage(Map<String, Object> params);

    /**
     * 메시지 수정 SP 호출
     * SP_SYS_MESSAGE_UPDATE
     * @param params 수정 데이터 및 OUT 파라미터
     */
    void callUpdateMessage(Map<String, Object> params);

    /**
     * 메시지 삭제 SP 호출
     * SP_SYS_MESSAGE_DELETE
     * @param params 삭제 조건 및 OUT 파라미터
     */
    void callDeleteMessage(Map<String, Object> params);
}
