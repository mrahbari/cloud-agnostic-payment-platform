package com.payment.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Wallet Service - Main Application Entry Point.
 */
@SpringBootApplication(scanBasePackages = {"com.payment.wallet", "com.payment.common"})
@EntityScan(basePackages = {"com.payment.wallet.domain", "com.payment.common"})
@EnableJpaRepositories(basePackages = "com.payment.wallet.repository")
public class WalletServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WalletServiceApplication.class, args);
    }
}
