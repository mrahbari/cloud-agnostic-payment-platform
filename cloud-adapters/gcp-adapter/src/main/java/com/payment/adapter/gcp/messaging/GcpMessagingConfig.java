package com.payment.adapter.gcp.messaging;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * GCP Pub/Sub configuration.
 * Configuration properties are loaded from application-gcp.yml.
 */
@Configuration
@Profile("gcp")
public class GcpMessagingConfig {
    // Configuration is handled via application-gcp.yml
    // Publishers are created on-demand by GcpMessagingAdapter
}
