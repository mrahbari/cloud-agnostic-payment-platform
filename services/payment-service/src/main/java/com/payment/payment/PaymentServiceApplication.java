package com.payment.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Payment Service - Main Application Entry Point.
 * Handles payment authorization, capture, refund, and settlement lifecycle.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.payment", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.payment.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.payment.repository")
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
