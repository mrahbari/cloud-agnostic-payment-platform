package com.payment.adapter.aws.messaging;

import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessageContext;
import com.payment.common.port.out.MessageHandler;
import com.payment.common.port.out.MessagingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * AWS SNS/SQS implementation of MessagingPort.
 * Uses SNS for publishing events and SQS for consuming messages.
 */
@Component
@Profile("aws")
@RequiredArgsConstructor
@Slf4j
public class AwsMessagingAdapter implements MessagingPort {

    private final SnsClient snsClient;
    private final SqsClient sqsClient;

    @Override
    public void send(String destination, Object message) {
        send(destination, message, Map.of());
    }

    @Override
    public void send(String destination, Object message, Map<String, String> headers) {
        // Determine if destination is SNS topic or SQS queue
        if (destination.startsWith("arn:aws:sns") || destination.contains(".sns")) {
            sendToSns(destination, message, headers);
        } else {
            sendToSqs(destination, message, headers);
        }
    }

    private void sendToSns(String topicArn, Object message, Map<String, String> headers) {
        log.debug("Sending message to SNS topic: {}", topicArn);
        try {
            String messageBody = message instanceof String 
                    ? (String) message 
                    : convertToJson(message);

            PublishRequest request = PublishRequest.builder()
                    .topicArn(topicArn)
                    .message(messageBody)
                    .build();

            snsClient.publish(request);
            log.debug("Message published to SNS topic: {}", topicArn);
        } catch (Exception e) {
            log.error("Failed to publish message to SNS topic: {}", topicArn, e);
            throw new RuntimeException("Failed to publish to SNS", e);
        }
    }

    private void sendToSqs(String queueUrl, Object message, Map<String, String> headers) {
        log.debug("Sending message to SQS queue: {}", queueUrl);
        try {
            String messageBody = message instanceof String 
                    ? (String) message 
                    : convertToJson(message);

            SendMessageRequest.Builder requestBuilder = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBody);

            // Add message attributes from headers
            Map<String, MessageAttributeValue> attributes = new HashMap<>();
            headers.forEach((key, value) -> 
                attributes.put(key, MessageAttributeValue.builder()
                    .dataType("String")
                    .stringValue(value)
                    .build())
            );
            requestBuilder.messageAttributes(attributes);

            sqsClient.sendMessage(requestBuilder.build());
            log.debug("Message sent to SQS queue: {}", queueUrl);
        } catch (Exception e) {
            log.error("Failed to send message to SQS queue: {}", queueUrl, e);
            throw new RuntimeException("Failed to send to SQS", e);
        }
    }

    @Override
    public void subscribe(String topic, MessageHandler handler) {
        // Subscription is handled via SQS queues subscribed to SNS topics
        // This method is a no-op for AWS implementation
        log.debug("Subscription for topic {} is handled via SQS queue subscription", topic);
    }

    @Override
    public void publishEvent(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.debug("Publishing domain event {} to SNS topic {}", event.getClass().getSimpleName(), topic);
        sendToSns(topic, event, Map.of());
    }

    @Override
    public String getTopicForEvent(DomainEvent event) {
        String eventType = event.getClass().getSimpleName();
        if (eventType.contains("Payment")) {
            return "payment.events";
        } else if (eventType.contains("Wallet")) {
            return "wallet.events";
        } else if (eventType.contains("User")) {
            return "user.events";
        } else if (eventType.contains("Fraud")) {
            return "fraud.events";
        }
        return "domain.events";
    }

    private String convertToJson(Object message) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert message to JSON", e);
        }
    }
}
