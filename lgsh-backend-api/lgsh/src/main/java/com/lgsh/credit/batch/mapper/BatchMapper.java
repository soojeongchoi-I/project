package com.lgsh.credit.batch.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 배치관리 Mapper
 * TB_BATCH_EXECUTION_HIST CRUD - SP 호출 방식
 */
@Mapper
public interface BatchMapper {

    /**
     * 배치 실행 이력 목록 조회 SP 호출
     * SP_BATCH_GET_HISTORY
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callGetBatchHistory(Map<String, Object> params);

    /**
     * 배치 실행 이력 상세 조회 SP 호출
     * SP_BATCH_GET_DETAIL
     * @param params 검색 조건 및 OUT 파라미터
     */
    void callGetBatchDetail(Map<String, Object> params);

    /**
     * 배치 수동 실행 (이력 생성) SP 호출
     * SP_BATCH_TRIGGER
     * @param params 실행 데이터 및 OUT 파라미터
     */
    void callTriggerBatch(Map<String, Object> params);

    /**
     * 배치 상태 업데이트 SP 호출
     * SP_BATCH_UPDATE_STATUS
     * @param params 상태 데이터 및 OUT 파라미터
     */
    void callUpdateBatchStatus(Map<String, Object> params);
}
