package com.leetjourney.alert_service.service.impl;

import com.leetjourney.alert_service.entity.Alert;
import com.leetjourney.alert_service.repository.AlertRepository;
import com.leetjourney.alert_service.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final AlertRepository alertRepository;

    public EmailServiceImpl(JavaMailSender mailSender, AlertRepository alertRepository) {
        this.mailSender = mailSender;
        this.alertRepository = alertRepository;
    }

    @Override
    public void sendEmail(String to, String subject, String body, Long userId) {
        log.info("Sending email to: {}, subject: {}", to, subject);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom("noreply@leetjourney.com");
        message.setSubject(subject);
        message.setText(body);

        final Alert alertSent = Alert.builder()
                .createdAt(LocalDateTime.now())
                .userId(userId)
                .build();

        try {
            mailSender.send(message);

            // Mark alert as successful
            alertSent.setSent(true);

            // Save to DB
            alertRepository.saveAndFlush(alertSent);
        } catch (MailException e) {
            log.error("Failed to send email to: {}", to, e);

            // Mark alert as failed
            alertSent.setSent(false);

            // Save to DB
            alertRepository.saveAndFlush(alertSent);

            return;
        }

        log.info("Email sent to: {}", to);
    }
}
