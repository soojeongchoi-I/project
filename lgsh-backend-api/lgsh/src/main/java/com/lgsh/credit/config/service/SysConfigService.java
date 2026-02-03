package com.lgsh.credit.config.service;

import com.lgsh.credit.config.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 시스템 환경설정 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigService {

    private final SysConfigMapper sysConfigMapper;

    // 환경설정 상수 - 인증
    private static final String AUTH_MAJOR_CODE = "AUTH";
    private static final String AUTH_MINOR_CODE = "001";
    private static final String MAX_LOGIN_FAIL_CNT_KEY = "MAX_LOGIN_FAIL_CNT";
    private static final int DEFAULT_MAX_LOGIN_FAIL_CNT = 5;

    // 환경설정 상수 - 계약 경고
    private static final String CONTRACT_MAJOR_CODE = "CONTRACT";
    private static final String CONTRACT_MINOR_CODE = "001";
    private static final String CONTRACT_WARNING_ENABLED_KEY = "CONTRACT_WARNING_ENABLED";
    private static final String CONTRACT_WARNING_DAYS_KEY = "CONTRACT_WARNING_DAYS";
    private static final String DEFAULT_CONTRACT_WARNING_ENABLED = "Y";
    private static final int DEFAULT_CONTRACT_WARNING_DAYS = 30;

    /**
     * 로그인 실패 최대 허용 횟수 조회
     * @return 최대 실패 횟수 (설정값이 없으면 기본값 5)
     */
    public int getMaxLoginFailCount() {
        try {
            String value = sysConfigMapper.getConfigValue(AUTH_MAJOR_CODE, AUTH_MINOR_CODE, MAX_LOGIN_FAIL_CNT_KEY);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.warn("[SysConfig] 로그인 실패 최대 횟수 조회 실패, 기본값 사용: {}", e.getMessage());
        }
        return DEFAULT_MAX_LOGIN_FAIL_CNT;
    }

    /**
     * 환경설정 값 조회 (문자열)
     */
    public String getConfigValue(String majorCode, String minorCode, String configKey) {
        return sysConfigMapper.getConfigValue(majorCode, minorCode, configKey);
    }

    /**
     * 환경설정 값 조회 (숫자, 기본값 지정)
     */
    public int getConfigValueAsInt(String majorCode, String minorCode, String configKey, int defaultValue) {
        try {
            String value = sysConfigMapper.getConfigValue(majorCode, minorCode, configKey);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.warn("[SysConfig] 환경설정 조회 실패 ({}:{}:{}), 기본값 사용: {}",
                    majorCode, minorCode, configKey, e.getMessage());
        }
        return defaultValue;
    }

    /**
     * 계약 만료 경고 활성화 여부 조회
     * @return 경고 활성화 여부 (기본값: Y)
     */
    public boolean isContractWarningEnabled() {
        try {
            String value = sysConfigMapper.getConfigValue(CONTRACT_MAJOR_CODE, CONTRACT_MINOR_CODE, CONTRACT_WARNING_ENABLED_KEY);
            if (value != null && !value.isEmpty()) {
                return "Y".equals(value);
            }
        } catch (Exception e) {
            log.warn("[SysConfig] 계약 경고 활성화 여부 조회 실패, 기본값 사용: {}", e.getMessage());
        }
        return "Y".equals(DEFAULT_CONTRACT_WARNING_ENABLED);
    }

    /**
     * 계약 만료 경고 시작 일수 조회
     * @return 만료 전 경고 시작 일수 (기본값: 30일)
     */
    public int getContractWarningDays() {
        try {
            String value = sysConfigMapper.getConfigValue(CONTRACT_MAJOR_CODE, CONTRACT_MINOR_CODE, CONTRACT_WARNING_DAYS_KEY);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.warn("[SysConfig] 계약 경고 일수 조회 실패, 기본값 사용: {}", e.getMessage());
        }
        return DEFAULT_CONTRACT_WARNING_DAYS;
    }
}
