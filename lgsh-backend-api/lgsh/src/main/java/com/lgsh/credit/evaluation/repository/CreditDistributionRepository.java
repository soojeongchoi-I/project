package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditDistributionDTO;

public interface CreditDistributionRepository {
    CreditDistributionDTO.CreditDistributionServiceResult fetchDistribution();
}
