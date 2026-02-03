package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditOutlierDTO;

public interface CreditOutlierRepository {
    CreditOutlierDTO.CreditOutlierServiceResult fetchOutliers(
            String variableSeq,
            String method,
            Double threshold
    );
}
