package com.lgsh.credit.model.config;

import com.lgsh.credit.config.service.SysConfigService;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Django AI Engine 연동 설정
 * TB_SYS_CONFIG 테이블에서 설정값을 읽어옴
 * - MAJOR_CODE: MODEL_CONFIG
 * - MINOR_CODE: ML_SERVICE
 */
@Slf4j
@Getter
@Component
@RequiredArgsConstructor
public class DjangoAiConfig {

    private final SysConfigService sysConfigService;

    // 환경설정 코드 상수
    private static final String MAJOR_CODE = "MODEL_CONFIG";
    private static final String MINOR_CODE = "ML_SERVICE";

    // 기본값 상수
    private static final String DEFAULT_BASE_URL = "http://localhost:8000";
    private static final String DEFAULT_XGBOOST_RUN_ENDPOINT = "/api/v1/credit/xgboost/run";
    private static final String DEFAULT_XGBOOST_BATCH_ENDPOINT = "/api/v1/credit/xgboost/batch/run";
    private static final String DEFAULT_LOGISTIC_RUN_ENDPOINT = "/api/v1/credit/run";
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    private static final int DEFAULT_READ_TIMEOUT = 300000;

    // 설정값 필드
    private String baseUrl;
    private String xgboostRunEndpoint;
    private String xgboostBatchEndpoint;
    private String logisticRunEndpoint;
    private int connectTimeout;
    private int readTimeout;

    /**
     * 애플리케이션 시작 시 DB에서 설정값 로드
     */
    @PostConstruct
    public void loadConfig() {
        log.info("[DjangoAiConfig] DB에서 ML 서비스 설정 로드 시작");

        try {
            // DB에서 설정값 조회
            this.baseUrl = getConfigOrDefault("BASE_URL", DEFAULT_BASE_URL);
            this.xgboostRunEndpoint = getConfigOrDefault("XGBOOST_RUN_ENDPOINT", DEFAULT_XGBOOST_RUN_ENDPOINT);
            this.xgboostBatchEndpoint = getConfigOrDefault("XGBOOST_BATCH_ENDPOINT", DEFAULT_XGBOOST_BATCH_ENDPOINT);
            this.logisticRunEndpoint = getConfigOrDefault("LOGISTIC_RUN_ENDPOINT", DEFAULT_LOGISTIC_RUN_ENDPOINT);
            this.connectTimeout = getConfigAsIntOrDefault("CONNECT_TIMEOUT", DEFAULT_CONNECT_TIMEOUT);
            this.readTimeout = getConfigAsIntOrDefault("READ_TIMEOUT", DEFAULT_READ_TIMEOUT);

            log.info("[DjangoAiConfig] ML 서비스 설정 로드 완료:");
            log.info("  - BASE_URL: {}", baseUrl);
            log.info("  - XGBOOST_RUN_ENDPOINT: {}", xgboostRunEndpoint);
            log.info("  - XGBOOST_BATCH_ENDPOINT: {}", xgboostBatchEndpoint);
            log.info("  - LOGISTIC_RUN_ENDPOINT: {}", logisticRunEndpoint);
            log.info("  - CONNECT_TIMEOUT: {}ms", connectTimeout);
            log.info("  - READ_TIMEOUT: {}ms", readTimeout);

        } catch (Exception e) {
            log.warn("[DjangoAiConfig] DB 설정 로드 실패, 기본값 사용: {}", e.getMessage());
            setDefaultValues();
        }
    }

    /**
     * 설정값을 DB에서 다시 로드 (런타임 갱신용)
     */
    public void reloadConfig() {
        log.info("[DjangoAiConfig] 설정값 재로드");
        loadConfig();
    }

    /**
     * XGBoost 전체 URL 반환
     */
    public String getXgboostRunUrl() {
        return baseUrl + xgboostRunEndpoint;
    }

    /**
     * XGBoost 배치 전체 URL 반환
     */
    public String getXgboostBatchUrl() {
        return baseUrl + xgboostBatchEndpoint;
    }

    /**
     * 로지스틱 회귀 전체 URL 반환
     */
    public String getLogisticRunUrl() {
        return baseUrl + logisticRunEndpoint;
    }

    // ==================== Private Methods ====================

    /**
     * DB에서 설정값 조회, 없으면 기본값 반환
     */
    private String getConfigOrDefault(String configKey, String defaultValue) {
        try {
            String value = sysConfigService.getConfigValue(MAJOR_CODE, MINOR_CODE, configKey);
            if (value != null && !value.isEmpty()) {
                return value;
            }
        } catch (Exception e) {
            log.debug("[DjangoAiConfig] 설정 조회 실패 ({}), 기본값 사용", configKey);
        }
        return defaultValue;
    }

    /**
     * DB에서 숫자 설정값 조회, 없으면 기본값 반환
     */
    private int getConfigAsIntOrDefault(String configKey, int defaultValue) {
        try {
            String value = sysConfigService.getConfigValue(MAJOR_CODE, MINOR_CODE, configKey);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.debug("[DjangoAiConfig] 숫자 설정 조회 실패 ({}), 기본값 사용", configKey);
        }
        return defaultValue;
    }

    /**
     * 기본값으로 설정 (DB 조회 실패 시)
     */
    private void setDefaultValues() {
        this.baseUrl = DEFAULT_BASE_URL;
        this.xgboostRunEndpoint = DEFAULT_XGBOOST_RUN_ENDPOINT;
        this.xgboostBatchEndpoint = DEFAULT_XGBOOST_BATCH_ENDPOINT;
        this.logisticRunEndpoint = DEFAULT_LOGISTIC_RUN_ENDPOINT;
        this.connectTimeout = DEFAULT_CONNECT_TIMEOUT;
        this.readTimeout = DEFAULT_READ_TIMEOUT;
    }
}
