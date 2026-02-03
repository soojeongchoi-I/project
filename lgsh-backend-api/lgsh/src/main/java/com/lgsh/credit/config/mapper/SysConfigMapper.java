package com.lgsh.credit.config.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 시스템 환경설정 Mapper
 */
@Mapper
public interface SysConfigMapper {

    /**
     * 환경설정 값 조회
     */
    @Select("SELECT CONFIG_VALUE FROM TB_SYS_CONFIG WHERE MAJOR_CODE = #{majorCode} AND MINOR_CODE = #{minorCode} AND CONFIG_KEY = #{configKey} AND USE_YN = 'Y'")
    String getConfigValue(@Param("majorCode") String majorCode,
                          @Param("minorCode") String minorCode,
                          @Param("configKey") String configKey);
}
