package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditRunDTO;
import com.lgsh.credit.evaluation.repository.CreditRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditRunService {

    private final CreditRunRepository creditRunRepository;

    public CreditRunDTO.CreditRunServiceResult runCredit(CreditRunDTO.CreditRunRequest request) {
        return creditRunRepository.runCreditEvaluation(request);
    }
}
