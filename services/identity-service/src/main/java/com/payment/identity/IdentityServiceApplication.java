package com.payment.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Identity Service - Main Application Entry Point.
 * Manages user accounts, authentication, and KYC verification.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.identity", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.identity.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.identity.repository")
public class IdentityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
    }
}
