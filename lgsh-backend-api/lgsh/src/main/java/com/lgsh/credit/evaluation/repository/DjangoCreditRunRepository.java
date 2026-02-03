package com.lgsh.credit.evaluation.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lgsh.credit.evaluation.dto.CreditRunDTO;
import com.lgsh.credit.model.config.DjangoAiConfig;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;

@Slf4j
@Repository
@RequiredArgsConstructor
public class DjangoCreditRunRepository implements CreditRunRepository {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final DjangoAiConfig djangoAiConfig;

    @Override
    public CreditRunDTO.CreditRunServiceResult runCreditEvaluation(CreditRunDTO.CreditRunRequest request) {
        String url = djangoAiConfig.getBaseUrl() + "/api/v1/credit/run";

        try {
            String payload = objectMapper.writeValueAsString(request);
            byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setContentLength(payloadBytes.length);
            HttpEntity<String> httpEntity = new HttpEntity<>(payload, headers);
            ResponseEntity<DjangoApiResponse> response = restTemplate.postForEntity(
                    url,
                    httpEntity,
                    DjangoApiResponse.class
            );

            DjangoApiResponse body = response.getBody();
            if (body == null) {
                return CreditRunDTO.CreditRunServiceResult.builder()
                        .success(false)
                        .code("ERR_CMN_000")
                        .message("AI service response is empty.")
                        .build();
            }

            if (!body.isSuccess()) {
                return CreditRunDTO.CreditRunServiceResult.builder()
                        .success(false)
                        .code(body.getCode())
                        .message(body.getMessage())
                        .build();
            }

            CreditRunDTO.CreditRunResponse data = body.getData();
            return CreditRunDTO.CreditRunServiceResult.builder()
                    .success(true)
                    .code(body.getCode())
                    .message(body.getMessage())
                    .data(data)
                    .build();
        } catch (Exception e) {
            log.error("AI credit run failed", e);
            return CreditRunDTO.CreditRunServiceResult.builder()
                    .success(false)
                    .code("ERR_CMN_000")
                    .message("AI credit run error.")
                    .build();
        }
    }

    @Data
    private static class DjangoApiResponse {
        private boolean success;
        private String code;
        private String message;
        private CreditRunDTO.CreditRunResponse data;
    }
}
