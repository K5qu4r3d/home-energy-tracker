package com.leetjourney.insight_service.service;

import com.leetjourney.insight_service.dto.InsightDto;

public interface InsightService {
    InsightDto getSavingTips(Long userId);
    InsightDto getOverview(Long userId);
}
