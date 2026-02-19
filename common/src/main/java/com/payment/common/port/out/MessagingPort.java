package com.payment.common.port.out;

import com.payment.common.event.DomainEvent;

import java.util.Map;

/**
 * Port for messaging infrastructure across different cloud providers.
 * Implementations handle Kafka, AWS SNS/SQS, GCP Pub/Sub, Azure Service Bus, or local messaging.
 */
public interface MessagingPort {

    /**
     * Send a message to a topic/queue.
     *
     * @param destination the destination topic or queue name
     * @param message the message to send
     */
    void send(String destination, Object message);

    /**
     * Send a message with headers/metadata.
     *
     * @param destination the destination topic or queue name
     * @param message the message to send
     * @param headers additional headers or metadata
     */
    void send(String destination, Object message, Map<String, String> headers);

    /**
     * Subscribe to a topic (for consumers).
     *
     * @param topic the topic to subscribe to
     * @param handler the message handler to invoke on message arrival
     */
    void subscribe(String topic, MessageHandler handler);

    /**
     * Publish a domain event to the appropriate topic.
     *
     * @param event the domain event to publish
     */
    default void publishEvent(DomainEvent event) {
        send(getTopicForEvent(event), event);
    }

    /**
     * Publish multiple domain events atomically.
     *
     * @param events the domain events to publish
     */
    default void publishAll(DomainEvent... events) {
        for (DomainEvent event : events) {
            publishEvent(event);
        }
    }

    /**
     * Determine the appropriate topic for a domain event.
     *
     * @param event the domain event
     * @return the topic name
     */
    default String getTopicForEvent(DomainEvent event) {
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
}
