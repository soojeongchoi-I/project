package com.lgsh.credit.code.mapper;

import com.lgsh.credit.code.vo.MajorCodeVO;
import com.lgsh.credit.code.vo.MinorCodeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 공통코드 Mapper 인터페이스
 * Oracle Stored Procedure 호출
 */
@Mapper
public interface CommonCodeMapper {

    // ==================== MAJOR CODE ====================

    /**
     * 대분류 코드 목록 조회
     * @param params - Map with keys: majorCode, majorCodeNm, useYn, page, size
     *               - OUT parameter: result (cursor), totalCount
     */
    void selectMajorCodeList(Map<String, Object> params);

    /**
     * 대분류 코드 단건 조회
     */
    MajorCodeVO selectMajorCode(@Param("majorCode") String majorCode);

    /**
     * 대분류 코드 등록
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -1: 중복)
     */
    void insertMajorCode(Map<String, Object> params);

    /**
     * 대분류 코드 수정
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -2: 존재하지 않음, -3: 시스템코드)
     */
    void updateMajorCode(Map<String, Object> params);

    /**
     * 대분류 코드 삭제
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, -2: 존재하지 않음, -3: 시스템코드, -4: 하위코드 존재)
     */
    void deleteMajorCode(Map<String, Object> params);

    // ==================== MINOR CODE ====================

    /**
     * 소분류 코드 목록 조회 (대분류 코드별)
     * @param params - Map with keys: majorCode, minorCode, minorCodeNm, useYn, page, size
     *               - OUT parameter: result (cursor), totalCount
     */
    void selectMinorCodeList(Map<String, Object> params);

    /**
     * 소분류 코드 단건 조회
     */
    MinorCodeVO selectMinorCode(
            @Param("majorCode") String majorCode,
            @Param("minorCode") String minorCode
    );

    /**
     * 소분류 코드 등록
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -1: 중복, -5: 대분류코드 없음)
     */
    void insertMinorCode(Map<String, Object> params);

    /**
     * 소분류 코드 수정
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, 0: 실패, -2: 존재하지 않음, -3: 시스템코드)
     */
    void updateMinorCode(Map<String, Object> params);

    /**
     * 소분류 코드 삭제
     * @param params - IN/OUT parameters
     * @return OUT 파라미터 result 값 (1: 성공, -2: 존재하지 않음, -3: 시스템코드)
     */
    void deleteMinorCode(Map<String, Object> params);

    // ==================== 공통 조회 (캐시/조회용) ====================

    /**
     * 공통코드 조회 (majorCode로 minorCode 목록 조회)
     * 캐시용 또는 Select Box 용도
     */
    List<MinorCodeVO> selectCodeListByMajorCode(@Param("majorCode") String majorCode);
}
