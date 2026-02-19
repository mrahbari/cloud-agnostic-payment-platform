package com.payment.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Global retry configuration for retryable operations.
 * Enables @Retryable annotation support across the application.
 */
@Configuration
@EnableRetry
public class RetryConfig {
    // Retry behavior is configured via @Retryable annotations on individual methods
    // Default: 3 attempts with exponential backoff
}
