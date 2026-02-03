package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditMissingPatternDTO;

public interface CreditMissingPatternRepository {
    CreditMissingPatternDTO.CreditMissingPatternServiceResult fetchMissingPatterns(
            String variableSeq,
            String startDate,
            String endDate
    );
}
