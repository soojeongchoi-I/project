package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditOutlierDTO;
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
public class DjangoCreditOutlierRepository implements CreditOutlierRepository {

    private final RestTemplate restTemplate;
    private final DjangoAiConfig djangoAiConfig;

    @Override
    public CreditOutlierDTO.CreditOutlierServiceResult fetchOutliers(
            String variableSeq,
            String method,
            Double threshold
    ) {
        String url = djangoAiConfig.getBaseUrl() + "/api/v1/analysis/outliers/" + variableSeq;
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("method", method == null ? "Z-Score" : method)
                .queryParam("threshold", threshold == null ? 3 : threshold);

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
                return CreditOutlierDTO.CreditOutlierServiceResult.builder()
                        .success(false)
                        .code("ERR_CMN_000")
                        .message("AI service response is empty.")
                        .build();
            }

            if (!body.isSuccess()) {
                return CreditOutlierDTO.CreditOutlierServiceResult.builder()
                        .success(false)
                        .code(body.getCode())
                        .message(body.getMessage())
                        .build();
            }

            return CreditOutlierDTO.CreditOutlierServiceResult.builder()
                    .success(true)
                    .code(body.getCode())
                    .message(body.getMessage())
                    .data(body.getData())
                    .build();
        } catch (Exception e) {
            log.error("AI outlier fetch failed", e);
            return CreditOutlierDTO.CreditOutlierServiceResult.builder()
                    .success(false)
                    .code("ERR_CMN_000")
                    .message("AI outlier fetch error.")
                    .build();
        }
    }

    @Data
    private static class DjangoApiResponse {
        private boolean success;
        private String code;
        private String message;
        private CreditOutlierDTO.CreditOutlierResponse data;
    }
}
