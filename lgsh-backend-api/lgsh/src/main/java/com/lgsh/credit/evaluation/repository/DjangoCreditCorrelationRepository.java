package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditCorrelationDTO;
import com.lgsh.credit.model.config.DjangoAiConfig;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Repository
@RequiredArgsConstructor
public class DjangoCreditCorrelationRepository implements CreditCorrelationRepository {

    private final RestTemplate restTemplate;
    private final DjangoAiConfig djangoAiConfig;

    @Override
    public CreditCorrelationDTO.CreditCorrelationServiceResult fetchCorrelation(String modelId) {
        String url = djangoAiConfig.getBaseUrl() + "/api/v1/analysis";
        if (modelId != null && !modelId.isBlank()) {
            url += "?modelId=" + modelId;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> httpEntity = new HttpEntity<>(headers);
            ResponseEntity<DjangoApiResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    httpEntity,
                    DjangoApiResponse.class
            );

            DjangoApiResponse body = response.getBody();
            if (body == null) {
                return CreditCorrelationDTO.CreditCorrelationServiceResult.builder()
                        .success(false)
                        .code("ERR_CMN_000")
                        .message("AI service response is empty.")
                        .build();
            }

            if (!body.isSuccess()) {
                return CreditCorrelationDTO.CreditCorrelationServiceResult.builder()
                        .success(false)
                        .code(body.getCode())
                        .message(body.getMessage())
                        .build();
            }

            CreditCorrelationDTO.CreditCorrelationResponse data = body.getData();
            return CreditCorrelationDTO.CreditCorrelationServiceResult.builder()
                    .success(true)
                    .code(body.getCode())
                    .message(body.getMessage())
                    .data(data)
                    .build();
        } catch (Exception e) {
            log.error("AI correlation fetch failed", e);
            return CreditCorrelationDTO.CreditCorrelationServiceResult.builder()
                    .success(false)
                    .code("ERR_CMN_000")
                    .message("AI correlation fetch error.")
                    .build();
        }
    }

    @Data
    private static class DjangoApiResponse {
        private boolean success;
        private String code;
        private String message;
        private CreditCorrelationDTO.CreditCorrelationResponse data;
    }
}
