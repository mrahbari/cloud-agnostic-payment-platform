package com.payment.notification.service;

public interface NotificationUseCase {
    void sendEmail(String recipient, String subject, String body);
    void sendSms(String recipient, String message);
    void sendWebhook(String url, Object payload);
}
