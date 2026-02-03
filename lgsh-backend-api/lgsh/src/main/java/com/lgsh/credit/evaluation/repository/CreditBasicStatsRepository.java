package com.lgsh.credit.evaluation.repository;

import com.lgsh.credit.evaluation.dto.CreditBasicStatsDTO;

public interface CreditBasicStatsRepository {
    CreditBasicStatsDTO.CreditBasicStatsServiceResult fetchBasicStats(Integer page, Integer size, String search, String modelId);
}
