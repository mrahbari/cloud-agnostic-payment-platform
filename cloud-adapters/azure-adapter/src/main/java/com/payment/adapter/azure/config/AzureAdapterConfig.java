package com.payment.adapter.azure.config;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.payment.adapter.azure.cache.AzureCacheAdapter;
import com.payment.adapter.azure.messaging.AzureMessagingAdapter;
import com.payment.adapter.azure.observability.AzureObservabilityAdapter;
import com.payment.adapter.azure.secrets.AzureSecretsAdapter;
import com.payment.common.port.out.CachePort;
import com.payment.common.port.out.MessagingPort;
import com.payment.common.port.out.ObservabilityPort;
import com.payment.common.port.out.SecretsPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Azure adapter configuration.
 * Activates when spring.profiles.active includes 'azure'.
 */
@Configuration
@Profile("azure")
@EnableRetry
public class AzureAdapterConfig {

    @Value("${azure.keyvault.uri}")
    private String keyVaultUri;

    @Bean
    public SecretClient secretClient() {
        return new SecretClientBuilder()
                .vaultUrl(keyVaultUri)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();
    }

    @Bean
    public SecretsPort azureSecretsPort(SecretClient client, ObjectMapper mapper) {
        return new AzureSecretsAdapter(client, mapper);
    }

    @Bean
    public MessagingPort azureMessagingPort() {
        return new AzureMessagingAdapter();
    }

    @Bean
    public CachePort azureCachePort(RedisTemplate<String, Object> redisTemplate) {
        return new AzureCacheAdapter(redisTemplate);
    }

    @Bean
    public ObservabilityPort azureObservabilityPort() {
        return new AzureObservabilityAdapter();
    }
}
