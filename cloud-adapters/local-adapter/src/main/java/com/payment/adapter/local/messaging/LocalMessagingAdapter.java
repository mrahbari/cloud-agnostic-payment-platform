package com.payment.adapter.local.messaging;

import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessageContext;
import com.payment.common.port.out.MessageHandler;
import com.payment.common.port.out.MessagingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Local Kafka-based implementation of MessagingPort.
 * Uses embedded Kafka or Docker-based Kafka for local development.
 */
@Component
@Profile("local")
@RequiredArgsConstructor
@Slf4j
public class LocalMessagingAdapter implements MessagingPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void send(String destination, Object message) {
        send(destination, message, Map.of());
    }

    @Override
    public void send(String destination, Object message, Map<String, String> headers) {
        log.info("📨 Sending message to local Kafka topic: {}", destination);
        log.debug("Message payload: {}", message);
        kafkaTemplate.send(destination, message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send message to local Kafka: {}", destination, ex);
                    } else {
                        log.debug("Message sent to local Kafka: {} (offset: {})", 
                                destination, result.getRecordMetadata().offset());
                    }
                });
    }

    @Override
    public void subscribe(String topic, MessageHandler handler) {
        log.debug("Subscription for topic {} is handled via @KafkaListener in local mode", topic);
    }

    @Override
    public void publishEvent(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.info("📢 Publishing domain event {} to local Kafka topic: {}", 
                event.getClass().getSimpleName(), topic);
        kafkaTemplate.send(topic, getAggregateId(event), event);
    }

    @Override
    public void publishAll(DomainEvent... events) {
        for (DomainEvent event : events) {
            publishEvent(event);
        }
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

    private String getAggregateId(DomainEvent event) {
        try {
            return (String) event.getClass().getMethod("getAggregateId").invoke(event);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
