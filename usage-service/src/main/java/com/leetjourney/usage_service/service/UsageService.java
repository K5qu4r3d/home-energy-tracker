package com.leetjourney.usage_service.service;

import com.leetjourney.kafka.event.EnergyUsageEvent;
import com.leetjourney.usage_service.dto.UsageDto;

public interface UsageService {
    void energyUsageEvent(EnergyUsageEvent event);
    void aggregateDeviceEnergyUsage();
    UsageDto getXDaysUsageForUser(Long userId, int days);
}
