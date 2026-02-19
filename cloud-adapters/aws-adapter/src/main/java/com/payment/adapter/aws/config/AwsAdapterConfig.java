package com.payment.adapter.aws.config;

import com.payment.adapter.aws.cache.AwsCacheAdapter;
import com.payment.adapter.aws.messaging.AwsMessagingAdapter;
import com.payment.adapter.aws.observability.AwsObservabilityAdapter;
import com.payment.adapter.aws.secrets.AwsSecretsAdapter;
import com.payment.common.port.out.CachePort;
import com.payment.common.port.out.MessagingPort;
import com.payment.common.port.out.ObservabilityPort;
import com.payment.common.port.out.SecretsPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.EnableRetry;
import software.amazon.awssdk.regions.providers.AwsRegionProvider;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * AWS adapter configuration.
 * Activates when spring.profiles.active includes 'aws'.
 */
@Configuration
@Profile("aws")
@EnableRetry
public class AwsAdapterConfig {

    @Bean
    public SecretsPort awsSecretsPort(SecretsManagerClient client, ObjectMapper mapper) {
        return new AwsSecretsAdapter(client, mapper);
    }

    @Bean
    public MessagingPort awsMessagingPort(SnsClient snsClient, SqsClient sqsClient) {
        return new AwsMessagingAdapter(snsClient, sqsClient);
    }

    @Bean
    public CachePort awsCachePort(RedisTemplate<String, Object> redisTemplate) {
        return new AwsCacheAdapter(redisTemplate);
    }

    @Bean
    public ObservabilityPort awsObservabilityPort() {
        return new AwsObservabilityAdapter();
    }
}
