package com.lgsh.credit.model.client;

import com.lgsh.credit.model.config.DjangoAiConfig;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Django AI Engine 연동 클라이언트
 * XGBoost, 로지스틱 회귀 등 ML 모델 학습 API 호출
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DjangoAiClient {

    private final RestTemplate creditApiRestTemplate;
    private final DjangoAiConfig djangoAiConfig;

    /**
     * XGBoost 단일 개인 신용평가 실행
     *
     * @param personId 개인 ID
     * @param modelId  모델 ID
     * @param userId   실행 사용자 ID
     * @return Django API 응답
     */
    public Map<String, Object> runXgboostPredict(String personId, String modelId, String userId) {
        log.info("[DjangoAI] XGBoost 신용평가 요청: personId={}, modelId={}", personId, modelId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("personId", personId);
        requestBody.put("modelId", modelId);

        HttpHeaders headers = createHeaders(userId);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            String url = djangoAiConfig.getXgboostRunUrl();
            log.debug("[DjangoAI] 요청 URL: {}", url);

            ResponseEntity<Map> response = creditApiRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("[DjangoAI] XGBoost 신용평가 성공: personId={}", personId);
                return response.getBody();
            } else {
                log.error("[DjangoAI] XGBoost 신용평가 실패: status={}", response.getStatusCode());
                throw new BusinessException(ErrorCode.AI_SERVICE_ERROR);
            }
        } catch (RestClientException e) {
            log.error("[DjangoAI] XGBoost API 호출 오류: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.AI_SERVICE_UNAVAILABLE);
        }
    }

    /**
     * XGBoost 모델 학습 실행 (비동기)
     * 모델 관리에서 '학습' 버튼 클릭 시 호출
     *
     * @param modelId       모델 ID
     * @param userId        실행 사용자 ID
     * @param hyperParams   하이퍼파라미터 (선택)
     * @return CompletableFuture로 비동기 처리
     */
    @Async
    public CompletableFuture<Map<String, Object>> startXgboostTraining(
            String modelId,
            String userId,
            Map<String, Object> hyperParams
    ) {
        log.info("[DjangoAI] XGBoost 학습 시작 요청: modelId={}", modelId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("modelId", modelId);
        requestBody.put("mode", "all");  // 전체 데이터로 학습
        requestBody.put("batchDesc", "Model Training from UI");

        if (hyperParams != null && !hyperParams.isEmpty()) {
            requestBody.put("hyperParams", hyperParams);
        }

        HttpHeaders headers = createHeaders(userId);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            String url = djangoAiConfig.getXgboostRunUrl();
            log.debug("[DjangoAI] 학습 요청 URL: {}", url);

            ResponseEntity<Map> response = creditApiRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("[DjangoAI] XGBoost 학습 요청 성공: modelId={}", modelId);
                return CompletableFuture.completedFuture(response.getBody());
            } else {
                log.error("[DjangoAI] XGBoost 학습 요청 실패: status={}", response.getStatusCode());
                return CompletableFuture.failedFuture(
                        new BusinessException(ErrorCode.AI_SERVICE_ERROR)
                );
            }
        } catch (RestClientException e) {
            log.error("[DjangoAI] XGBoost 학습 API 호출 오류: {}", e.getMessage(), e);
            return CompletableFuture.failedFuture(
                    new BusinessException(ErrorCode.AI_SERVICE_UNAVAILABLE)
            );
        }
    }

    /**
     * 로지스틱 회귀 모델 학습 실행 (비동기)
     *
     * @param modelId  모델 ID
     * @param personId 개인 ID (단일 평가 시)
     * @param userId   실행 사용자 ID
     * @return CompletableFuture로 비동기 처리
     */
    @Async
    public CompletableFuture<Map<String, Object>> startLogisticTraining(
            String modelId,
            String personId,
            String userId
    ) {
        log.info("[DjangoAI] 로지스틱 회귀 학습 시작 요청: modelId={}", modelId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("modelId", modelId);
        if (personId != null) {
            requestBody.put("personId", personId);
        }
        requestBody.put("mode", "all");
        requestBody.put("batchDesc", "Logistic Model Training from UI");

        HttpHeaders headers = createHeaders(userId);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            String url = djangoAiConfig.getLogisticRunUrl();
            log.debug("[DjangoAI] 학습 요청 URL: {}", url);

            ResponseEntity<Map> response = creditApiRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("[DjangoAI] 로지스틱 회귀 학습 요청 성공: modelId={}", modelId);
                return CompletableFuture.completedFuture(response.getBody());
            } else {
                log.error("[DjangoAI] 로지스틱 회귀 학습 요청 실패: status={}", response.getStatusCode());
                return CompletableFuture.failedFuture(
                        new BusinessException(ErrorCode.AI_SERVICE_ERROR)
                );
            }
        } catch (RestClientException e) {
            log.error("[DjangoAI] 로지스틱 회귀 학습 API 호출 오류: {}", e.getMessage(), e);
            return CompletableFuture.failedFuture(
                    new BusinessException(ErrorCode.AI_SERVICE_UNAVAILABLE)
            );
        }
    }

    /**
     * 공통 HTTP 헤더 생성
     */
    private HttpHeaders createHeaders(String userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-User-Id", userId != null ? userId : "system");
        return headers;
    }
}
