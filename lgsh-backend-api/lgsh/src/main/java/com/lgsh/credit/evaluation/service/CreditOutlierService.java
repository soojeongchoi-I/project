package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditOutlierDTO;
import com.lgsh.credit.evaluation.repository.CreditOutlierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditOutlierService {

    private final CreditOutlierRepository creditOutlierRepository;

    public CreditOutlierDTO.CreditOutlierServiceResult fetchOutliers(
            String variableSeq,
            String method,
            Double threshold
    ) {
        return creditOutlierRepository.fetchOutliers(variableSeq, method, threshold);
    }
}
