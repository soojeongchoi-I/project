package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditCorrelationDTO;

public interface CreditCorrelationRepository {
    CreditCorrelationDTO.CreditCorrelationServiceResult fetchCorrelation(String modelId);
}
