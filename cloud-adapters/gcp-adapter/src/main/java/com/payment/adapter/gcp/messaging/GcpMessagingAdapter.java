package com.payment.adapter.gcp.messaging;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutures;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessageContext;
import com.payment.common.port.out.MessageHandler;
import com.payment.common.port.out.MessagingPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * GCP Pub/Sub implementation of MessagingPort.
 */
@Component
@Profile("gcp")
@Slf4j
public class GcpMessagingAdapter implements MessagingPort {

    private final Map<String, Publisher> publisherCache = new ConcurrentHashMap<>();

    @Value("${gcp.project-id}")
    private String projectId;

    @Override
    public void send(String destination, Object message) {
        send(destination, message, Map.of());
    }

    @Override
    public void send(String destination, Object message, Map<String, String> headers) {
        log.debug("Sending message to GCP Pub/Sub topic: {}", destination);
        try {
            String messageBody = message instanceof String
                    ? (String) message
                    : convertToJson(message);

            ProjectTopicName topicName = ProjectTopicName.of(projectId, destination);
            Publisher publisher = getOrCreatePublisher(topicName);

            Map<String, String> attributes = new HashMap<>(headers);
            PubsubMessage pubsubMessage = PubsubMessage.newBuilder()
                    .setData(ByteString.copyFromUtf8(messageBody))
                    .putAllAttributes(attributes)
                    .build();

            ApiFuture<String> future = publisher.publish(pubsubMessage);
            ApiFutures.addCallback(future, new ApiFutureCallback<String>() {
                @Override
                public void onSuccess(String messageId) {
                    log.debug("Message published to topic: {} with ID: {}", destination, messageId);
                }

                @Override
                public void onFailure(Throwable t) {
                    log.error("Failed to publish message to topic: {}", destination, t);
                }
            }, null);
        } catch (Exception e) {
            log.error("Failed to send message to GCP Pub/Sub: {}", destination, e);
            throw new RuntimeException("Failed to publish to GCP Pub/Sub", e);
        }
    }

    @Override
    public void subscribe(String topic, MessageHandler handler) {
        log.debug("Subscription for topic {} is handled via GCP Pub/Sub subscription", topic);
    }

    @Override
    public void publishEvent(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.debug("Publishing domain event {} to GCP Pub/Sub topic: {}",
                event.getClass().getSimpleName(), topic);
        send(topic, event, Map.of());
    }

    private Publisher getOrCreatePublisher(ProjectTopicName topicName) {
        return publisherCache.computeIfAbsent(topicName.getTopic(), name -> {
            try {
                return Publisher.newBuilder(topicName).build();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create publisher for topic: " + topicName, e);
            }
        });
    }

    @Override
    public String getTopicForEvent(DomainEvent event) {
        String eventType = event.getClass().getSimpleName();
        if (eventType.contains("Payment")) {
            return "payment-events";
        } else if (eventType.contains("Wallet")) {
            return "wallet-events";
        } else if (eventType.contains("User")) {
            return "user-events";
        } else if (eventType.contains("Fraud")) {
            return "fraud-events";
        }
        return "domain-events";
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
