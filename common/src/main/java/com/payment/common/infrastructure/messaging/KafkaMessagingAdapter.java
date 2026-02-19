package com.payment.common.infrastructure.messaging;

import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessageContext;
import com.payment.common.port.out.MessageHandler;
import com.payment.common.port.out.MessagingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka-based implementation of MessagingPort.
 * This is the default messaging implementation that works across all cloud providers.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaMessagingAdapter implements MessagingPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void send(String destination, Object message) {
        send(destination, message, Map.of());
    }

    @Override
    public void send(String destination, Object message, Map<String, String> headers) {
        log.debug("Sending message to topic: {}", destination);
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(destination, message);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send message to topic: {}", destination, ex);
            } else {
                log.debug("Message sent successfully to topic: {} with offset: {}", 
                    destination, result.getRecordMetadata().offset());
            }
        });
    }

    @Override
    public void subscribe(String topic, MessageHandler handler) {
        // Subscription is handled via @KafkaListener annotations
        // This method is a no-op for Kafka-based implementation
        log.debug("Subscription for topic {} is handled via @KafkaListener", topic);
    }

    @Override
    public void publishEvent(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.debug("Publishing domain event {} to topic {}", event.getClass().getSimpleName(), topic);
        kafkaTemplate.send(topic, getAggregateId(event), event);
    }

    @Override
    public void publishAll(DomainEvent... events) {
        for (DomainEvent event : events) {
            publishEvent(event);
        }
    }

    private String getAggregateId(DomainEvent event) {
        try {
            return (String) event.getClass().getMethod("getAggregateId").invoke(event);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
