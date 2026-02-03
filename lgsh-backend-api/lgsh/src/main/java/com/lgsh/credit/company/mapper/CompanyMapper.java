package com.lgsh.credit.company.mapper;

import com.lgsh.credit.company.vo.CompanyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 원청사 Mapper 인터페이스
 */
@Mapper
public interface CompanyMapper {

    // ==================== SP 호출 (CRUD) ====================

    /**
     * 원청사 목록 조회 (SP 호출)
     * @param params keyword, companyType, contractStatus, page, size
     *               OUT: result (커서)
     */
    void selectCompanyListSP(Map<String, Object> params);

    /**
     * 원청사 상세 조회 (SP 호출)
     * @param params companyId
     *               OUT: result (커서)
     */
    void selectCompanyDetailSP(Map<String, Object> params);

    /**
     * 원청사 등록 (SP 호출)
     * @param params companyId, companyNm, companyType, businessNo, ceoNm, telNo, email,
     *               address, dbConnectionInfo, serviceUrl, contractStartDt, contractEndDt,
     *               useYn, regUserId
     *               OUT: resultCode, resultMsg
     */
    void insertCompany(Map<String, Object> params);

    /**
     * 원청사 수정 (SP 호출)
     * @param params companyId, companyNm, companyType, businessNo, ceoNm, telNo, email,
     *               address, dbConnectionInfo, serviceUrl, contractStartDt, contractEndDt,
     *               useYn, updUserId
     *               OUT: resultCode, resultMsg
     */
    void updateCompany(Map<String, Object> params);

    /**
     * 원청사 삭제 (SP 호출)
     * @param params companyId, delUserId
     *               OUT: resultCode, resultMsg
     */
    void deleteCompany(Map<String, Object> params);

    // ==================== 직접 SQL (간단 조회용) ====================

    /**
     * 원청사 목록 조회 (사용여부 필터링 가능) - 콤보박스용
     * @param useYn 사용여부 (null이면 전체 조회)
     * @return 원청사 목록
     */
    List<CompanyVO> selectCompanyList(@Param("useYn") String useYn);

    /**
     * 원청사 단건 조회
     * @param companyId 원청사 ID
     * @return 원청사 정보
     */
    CompanyVO selectCompany(@Param("companyId") String companyId);

    /**
     * 원청사 ID 존재 여부 확인
     * @param companyId 원청사 ID
     * @return 존재하면 true
     */
    boolean existsByCompanyId(@Param("companyId") String companyId);

    /**
     * 사업자번호 존재 여부 확인
     * @param businessNo 사업자번호
     * @return 존재하면 true
     */
    boolean existsByBusinessNo(@Param("businessNo") String businessNo);

    /**
     * 사업자번호 존재 여부 확인 (특정 원청사 제외)
     * @param businessNo 사업자번호
     * @param excludeCompanyId 제외할 원청사 ID
     * @return 존재하면 true
     */
    boolean existsByBusinessNoExcludeCompany(@Param("businessNo") String businessNo,
                                              @Param("excludeCompanyId") String excludeCompanyId);

    /**
     * 로그인 시 원청사 계약 상태 조회
     * @param companyId 원청사 ID
     * @return 계약 정보 (useYn, contractStartDt, contractEndDt, daysUntilExpiry)
     */
    Map<String, Object> selectContractStatusForLogin(@Param("companyId") String companyId);
}
