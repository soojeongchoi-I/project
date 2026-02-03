package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditRunDTO;

public interface CreditRunRepository {
    CreditRunDTO.CreditRunServiceResult runCreditEvaluation(CreditRunDTO.CreditRunRequest request);
}
