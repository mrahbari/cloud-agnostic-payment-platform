package com.payment.adapter.gcp.config;

import com.payment.adapter.gcp.cache.GcpCacheAdapter;
import com.payment.adapter.gcp.messaging.GcpMessagingAdapter;
import com.payment.adapter.gcp.observability.GcpObservabilityAdapter;
import com.payment.adapter.gcp.secrets.GcpSecretsAdapter;
import com.payment.common.port.out.CachePort;
import com.payment.common.port.out.MessagingPort;
import com.payment.common.port.out.ObservabilityPort;
import com.payment.common.port.out.SecretsPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.EnableRetry;

/**
 * GCP adapter configuration.
 * Activates when spring.profiles.active includes 'gcp'.
 */
@Configuration
@Profile("gcp")
@EnableRetry
public class GcpAdapterConfig {

    @Bean
    public SecretsPort gcpSecretsPort(SecretManagerServiceClient client, ObjectMapper mapper) {
        return new GcpSecretsAdapter(client, mapper);
    }

    @Bean
    public MessagingPort gcpMessagingPort() {
        return new GcpMessagingAdapter();
    }

    @Bean
    public CachePort gcpCachePort(RedisTemplate<String, Object> redisTemplate) {
        return new GcpCacheAdapter(redisTemplate);
    }

    @Bean
    public ObservabilityPort gcpObservabilityPort(@Value("${gcp.project-id:default-project}") String projectId) {
        return new GcpObservabilityAdapter(projectId);
    }
}
