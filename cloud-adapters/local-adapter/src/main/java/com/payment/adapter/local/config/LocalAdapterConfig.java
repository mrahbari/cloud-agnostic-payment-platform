package com.payment.adapter.local.config;

import com.payment.adapter.local.cache.LocalCacheAdapter;
import com.payment.adapter.local.messaging.LocalMessagingAdapter;
import com.payment.adapter.local.observability.LocalObservabilityAdapter;
import com.payment.adapter.local.secrets.LocalSecretsAdapter;
import com.payment.common.port.out.CachePort;
import com.payment.common.port.out.MessagingPort;
import com.payment.common.port.out.ObservabilityPort;
import com.payment.common.port.out.SecretsPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Local adapter configuration.
 * Activates when spring.profiles.active includes 'local'.
 */
@Configuration
@Profile("local")
@EnableRetry
public class LocalAdapterConfig {

    @Bean
    public SecretsPort localSecretsPort(ObjectMapper mapper) {
        return new LocalSecretsAdapter(mapper);
    }

    @Bean
    public MessagingPort localMessagingPort(KafkaTemplate<String, Object> kafkaTemplate) {
        return new LocalMessagingAdapter(kafkaTemplate);
    }

    @Bean
    public CachePort localCachePort() {
        return new LocalCacheAdapter();
    }

    @Bean
    public ObservabilityPort localObservabilityPort() {
        return new LocalObservabilityAdapter();
    }
}
