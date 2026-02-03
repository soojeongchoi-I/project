package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditDistributionDTO;
import com.lgsh.credit.evaluation.repository.CreditDistributionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditDistributionService {

    private final CreditDistributionRepository creditDistributionRepository;

    public CreditDistributionDTO.CreditDistributionServiceResult fetchDistribution() {
        return creditDistributionRepository.fetchDistribution();
    }
}
