package com.payment.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Notification Service - Main Application Entry Point.
 * Handles email, webhook, and event-driven notifications.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.notification", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.notification.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.notification.repository")
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
