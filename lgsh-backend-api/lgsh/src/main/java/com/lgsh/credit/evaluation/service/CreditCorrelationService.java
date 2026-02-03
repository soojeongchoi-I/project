package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditCorrelationDTO;
import com.lgsh.credit.evaluation.repository.CreditCorrelationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditCorrelationService {

    private final CreditCorrelationRepository creditCorrelationRepository;

    public CreditCorrelationDTO.CreditCorrelationServiceResult fetchCorrelation(String modelId) {
        return creditCorrelationRepository.fetchCorrelation(modelId);
    }
}
