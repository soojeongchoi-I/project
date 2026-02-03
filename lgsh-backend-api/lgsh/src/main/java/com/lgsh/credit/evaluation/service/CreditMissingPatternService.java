package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditMissingPatternDTO;
import com.lgsh.credit.evaluation.repository.CreditMissingPatternRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditMissingPatternService {

    private final CreditMissingPatternRepository creditMissingPatternRepository;

    public CreditMissingPatternDTO.CreditMissingPatternServiceResult fetchMissingPatterns(
            String variableSeq,
            String startDate,
            String endDate
    ) {
        return creditMissingPatternRepository.fetchMissingPatterns(variableSeq, startDate, endDate);
    }
}
