package com.payment.risk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Risk Service - Main Application Entry Point.
 * Handles fraud detection, risk scoring, and rule engine.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.risk", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.risk.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.risk.repository")
public class RiskServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RiskServiceApplication.class, args);
    }
}
