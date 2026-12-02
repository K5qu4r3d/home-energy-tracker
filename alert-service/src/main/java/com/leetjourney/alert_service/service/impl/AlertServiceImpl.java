package com.leetjourney.alert_service.service.impl;

import com.leetjourney.alert_service.client.DeviceClient;
import com.leetjourney.alert_service.client.UserClient;
import com.leetjourney.alert_service.dto.DeviceDto;
import com.leetjourney.alert_service.dto.UserDto;
import com.leetjourney.alert_service.service.AlertService;
import com.leetjourney.alert_service.service.EmailService;
import com.leetjourney.kafka.event.AlertingEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class AlertServiceImpl implements AlertService {
    private final EmailService emailService;
    private final UserClient userClient;
    private final DeviceClient deviceClient;

    public AlertServiceImpl(EmailService emailService,
                            UserClient userClient,
                            DeviceClient deviceClient) {
        this.emailService = emailService;
        this.userClient = userClient;
        this.deviceClient = deviceClient;
    }

    @Override
    @KafkaListener(topics = "energy-alerts", groupId = "alert-service")
    public void energyUsageAlertEvent(AlertingEvent event) {
        log.info("Received alert event: {}", event);

        // Add more information about users and their devices
        UserDto user = userClient.getUser(event.getUserId());

        // Send email alert
        final String subject = "Energy Usage Alert for User " + event.getUserId();
        final String message = "Alert: " + event.getMessage()
                + "\nThreshold: " + event.getThreshold()
                + "\nEnergy Consumed: " + event.getEnergyConsumed()
                + "\nUser: " + user.name() + " " + user.surname();

        final StringBuilder builder = new StringBuilder();
        builder.append(message);

        List<DeviceDto> devices = deviceClient.getAllDevicesForUser(user.id());
        List<String> deviceNames = devices.stream().map(DeviceDto::name).toList();

        builder.append("\nDevices: ").append(deviceNames);

        emailService.sendEmail(event.getEmail(), subject, builder.toString(), event.getUserId());
    }
}
