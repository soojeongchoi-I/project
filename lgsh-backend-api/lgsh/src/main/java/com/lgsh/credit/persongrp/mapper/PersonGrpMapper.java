package com.lgsh.credit.persongrp.mapper;

import com.lgsh.credit.persongrp.vo.PersonGrpVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 관리그룹 Mapper 인터페이스
 * Oracle Stored Procedure 호출
 */
@Mapper
public interface PersonGrpMapper {

    /**
     * 관리그룹 목록 조회 (페이징 지원)
     * @param params - Map with keys: personGrp, personGrpNm, companyId, userId, useYn, page, size
     *               - OUT parameter: result (cursor)
     */
    void selectPersonGrpList(Map<String, Object> params);

    /**
     * 관리그룹 단건 조회
     */
    PersonGrpVO selectPersonGrp(
            @Param("personGrp") String personGrp,
            @Param("userId") String userId
    );

    /**
     * 관리그룹 등록
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -1: 중복)
     */
    void insertPersonGrp(Map<String, Object> params);

    /**
     * 관리그룹 수정
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -2: 존재하지 않음)
     */
    void updatePersonGrp(Map<String, Object> params);

    /**
     * 관리그룹 삭제 (논리삭제)
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -2: 존재하지 않음)
     */
    void deletePersonGrp(Map<String, Object> params);

    /**
     * 관리그룹 배치 등록
     */
    void batchInsertPersonGrp(Map<String, Object> params);
}
