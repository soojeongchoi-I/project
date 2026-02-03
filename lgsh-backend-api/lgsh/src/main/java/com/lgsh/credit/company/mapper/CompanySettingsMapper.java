package com.lgsh.credit.company.mapper;

import org.apache.ibatis.annotations.Mapper;
import java.util.Map;

/**
 * 원청사 설정(라이선스) Mapper
 */
@Mapper
public interface CompanySettingsMapper {

    /**
     * 원청사 설정 목록 조회 (SP 호출)
     * @param params 검색 조건
     */
    void callGetSettingsList(Map<String, Object> params);

    /**
     * 원청사 라이선스 정보 단건 조회 (SP 호출)
     * @param params companyId 포함
     */
    void callGetLicense(Map<String, Object> params);

    /**
     * 원청사 라이선스 정보 수정 (SP 호출)
     * @param params companyId, maxUsers, updUserId 포함
     */
    void callUpdateLicense(Map<String, Object> params);

    /**
     * 사용자 등록 전 라이선스 체크 (SP 호출)
     * @param params companyId 포함
     */
    void callCheckLicense(Map<String, Object> params);
}
