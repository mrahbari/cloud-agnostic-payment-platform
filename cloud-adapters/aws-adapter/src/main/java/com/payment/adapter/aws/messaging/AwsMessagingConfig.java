package com.payment.adapter.aws.messaging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.regions.providers.AwsRegionProvider;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * AWS SNS and SQS client configuration.
 */
@Configuration
@Profile("aws")
public class AwsMessagingConfig {

    @Bean
    public SnsClient snsClient(AwsRegionProvider regionProvider) {
        return SnsClient.builder()
                .region(regionProvider.getRegion())
                .build();
    }

    @Bean
    public SqsClient sqsClient(AwsRegionProvider regionProvider) {
        return SqsClient.builder()
                .region(regionProvider.getRegion())
                .build();
    }
}
