package com.lgsh.credit.model.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 모델관리 Mapper
 * Oracle Stored Procedure 호출
 */
@Mapper
public interface ModelMapper {

    /**
     * 모델 목록 조회 (SP 호출)
     * SP_SELECT_MODEL_LIST
     */
    void selectModelList(Map<String, Object> params);

    /**
     * 모델 상세 조회 (SP 호출)
     * SP_SELECT_MODEL_DETAIL
     */
    void selectModelDetail(Map<String, Object> params);

    /**
     * 모델 등록 (SP 호출)
     * SP_INSERT_MODEL
     */
    void insertModel(Map<String, Object> params);

    /**
     * 모델 수정 (SP 호출)
     * SP_UPDATE_MODEL
     */
    void updateModel(Map<String, Object> params);

    /**
     * 모델 상태 업데이트 (SP 호출)
     * SP_UPDATE_MODEL_STATUS
     */
    void updateModelStatus(Map<String, Object> params);

    /**
     * 모델 성능 지표 업데이트 (SP 호출)
     * SP_UPDATE_MODEL_METRICS
     */
    void updateModelMetrics(Map<String, Object> params);

    /**
     * 모델 학습 진행 상태 업데이트 (SP 호출)
     * SP_UPDATE_MODEL_PROGRESS
     */
    void updateModelProgress(Map<String, Object> params);

    /**
     * 모델 변수 일괄 등록 준비 (SP 호출)
     * SP_INSERT_MODEL_VARIABLES
     */
    void prepareModelVariables(Map<String, Object> params);
}
