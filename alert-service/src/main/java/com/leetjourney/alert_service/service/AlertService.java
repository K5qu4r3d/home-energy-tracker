package com.leetjourney.alert_service.service;

import com.leetjourney.kafka.event.AlertingEvent;

public interface AlertService {
    void energyUsageAlertEvent(AlertingEvent event);
}
