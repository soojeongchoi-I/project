package com.lgsh.credit.evaluation.service;

import com.lgsh.credit.evaluation.dto.CreditBasicStatsDTO;
import com.lgsh.credit.evaluation.repository.CreditBasicStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreditBasicStatsService {

    private final CreditBasicStatsRepository creditBasicStatsRepository;

    public CreditBasicStatsDTO.CreditBasicStatsServiceResult fetchBasicStats(Integer page, Integer size, String search, String modelId) {
        return creditBasicStatsRepository.fetchBasicStats(page, size, search, modelId);
    }
}
