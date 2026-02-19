package com.payment.notification.service;

import com.payment.common.event.NotificationEvent;
import com.payment.notification.service.NotificationUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationApplicationService implements NotificationUseCase {

    @Override
    public void sendEmail(String recipient, String subject, String body) {
        log.info("Sending email to {}: {}", recipient, subject);
        // Implement via AWS SES or SendGrid
    }

    @Override
    public void sendSms(String recipient, String message) {
        log.info("Sending SMS to {}: {}", recipient, message);
        // Implement via AWS SNS or Twilio
    }

    @Override
    public void sendWebhook(String url, Object payload) {
        log.info("Sending webhook to {}: {}", url, payload);
        // Implement HTTP POST to webhook URL
    }
}
