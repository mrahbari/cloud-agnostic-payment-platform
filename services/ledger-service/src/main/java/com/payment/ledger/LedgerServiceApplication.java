package com.payment.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Ledger Service - Main Application Entry Point.
 * Manages double-entry accounting and immutable financial records.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.ledger", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.ledger.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.ledger.repository")
public class LedgerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LedgerServiceApplication.class, args);
    }
}
