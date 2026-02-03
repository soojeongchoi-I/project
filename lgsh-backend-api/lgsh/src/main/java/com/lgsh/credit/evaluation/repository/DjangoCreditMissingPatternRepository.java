package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditMissingPatternDTO;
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
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Repository
@RequiredArgsConstructor
public class DjangoCreditMissingPatternRepository implements CreditMissingPatternRepository {

    private final RestTemplate restTemplate;
    private final DjangoAiConfig djangoAiConfig;

    @Override
    public CreditMissingPatternDTO.CreditMissingPatternServiceResult fetchMissingPatterns(
            String variableSeq,
            String startDate,
            String endDate
    ) {
        String url = djangoAiConfig.getBaseUrl() + "/api/v1/analysis/missing/" + (variableSeq == null ? "0" : variableSeq);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
        if (startDate != null && !startDate.isBlank()) {
            builder.queryParam("startDate", startDate);
        }
        if (endDate != null && !endDate.isBlank()) {
            builder.queryParam("endDate", endDate);
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> httpEntity = new HttpEntity<>(headers);
            ResponseEntity<DjangoApiResponse> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    httpEntity,
                    DjangoApiResponse.class
            );

            DjangoApiResponse body = response.getBody();
            if (body == null) {
                return CreditMissingPatternDTO.CreditMissingPatternServiceResult.builder()
                        .success(false)
                        .code("ERR_CMN_000")
                        .message("AI service response is empty.")
                        .build();
            }

            if (!body.isSuccess()) {
                return CreditMissingPatternDTO.CreditMissingPatternServiceResult.builder()
                        .success(false)
                        .code(body.getCode())
                        .message(body.getMessage())
                        .build();
            }

            return CreditMissingPatternDTO.CreditMissingPatternServiceResult.builder()
                    .success(true)
                    .code(body.getCode())
                    .message(body.getMessage())
                    .data(body.getData())
                    .build();
        } catch (Exception e) {
            log.error("AI missing pattern fetch failed", e);
            return CreditMissingPatternDTO.CreditMissingPatternServiceResult.builder()
                    .success(false)
                    .code("ERR_CMN_000")
                    .message("AI missing pattern fetch error.")
                    .build();
        }
    }

    @Data
    private static class DjangoApiResponse {
        private boolean success;
        private String code;
        private String message;
        private CreditMissingPatternDTO.CreditMissingPatternResponse data;
    }
}
