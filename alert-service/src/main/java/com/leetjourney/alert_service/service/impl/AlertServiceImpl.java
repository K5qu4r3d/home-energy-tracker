package com.leetjourney.alert_service.service.impl;

import com.leetjourney.alert_service.entity.Device;
import com.leetjourney.alert_service.entity.User;
import com.leetjourney.alert_service.exception.DeviceNotFoundException;
import com.leetjourney.alert_service.exception.UserNotFoundException;
import com.leetjourney.alert_service.repository.DeviceRepository;
import com.leetjourney.alert_service.repository.UserRepository;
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
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;

    public AlertServiceImpl(EmailService emailService,
                            UserRepository userRepository,
                            DeviceRepository deviceRepository) {
        this.emailService = emailService;
        this.userRepository = userRepository;
        this.deviceRepository = deviceRepository;
    }

    @Override
    @KafkaListener(topics = "energy-alerts", groupId = "alert-service")
    public void energyUsageAlertEvent(AlertingEvent event) {
        log.info("Received alert event: {}", event);

        // Add more information about users and their devices
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // Send email alert
        final String subject = "Energy Usage Alert for User " + event.getUserId();
        final String message = "Alert: " + event.getMessage()
                + "\nThreshold: " + event.getThreshold()
                + "\nEnergy Consumed: " + event.getEnergyConsumed()
                + "\nUser: " + user.getName() + " " + user.getSurname();

        final StringBuilder builder = new StringBuilder();
        builder.append(message);

        List<String> deviceNames = deviceRepository.findDeviceNamesByUserId(user.getId());

        builder.append("\nDevices: ").append(deviceNames);

        emailService.sendEmail(event.getEmail(), subject, builder.toString(), event.getUserId());
    }
}
