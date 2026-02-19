package com.payment.adapter.azure.messaging;

import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * Azure Service Bus implementation of MessagingPort.
 */
@Component
@Profile("azure")
@Slf4j
public class AzureMessagingAdapter implements MessagingPort {

    private final Map<String, ServiceBusSenderClient> senderCache = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${azure.servicebus.connection-string:}")
    private String connectionString;

    @Override
    public void send(String destination, Object message) {
        send(destination, message, Map.of());
    }

    @Override
    public void send(String destination, Object message, Map<String, String> headers) {
        log.debug("Sending message to Azure Service Bus: {}", destination);
        try {
            String messageBody = message instanceof String
                    ? (String) message
                    : objectMapper.writeValueAsString(message);

            ServiceBusSenderClient sender = getOrCreateSender(destination);

            ServiceBusMessage messageObj = new ServiceBusMessage(messageBody);
            // Note: Application properties require Spring Cloud Azure for proper implementation
            // This is a placeholder - in production use Spring Cloud Azure Service Bus starter

            sender.sendMessage(messageObj);
            log.debug("Message sent to Azure Service Bus: {}", destination);
        } catch (Exception e) {
            log.error("Failed to send message to Azure Service Bus: {}", destination, e);
            throw new RuntimeException("Failed to send to Azure Service Bus", e);
        }
    }

    @Override
    public void subscribe(String topic, MessageHandler handler) {
        log.debug("Subscription for topic {} is handled via Azure Service Bus subscription", topic);
    }

    @Override
    public void publishEvent(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.debug("Publishing domain event {} to Azure Service Bus topic: {}",
                event.getClass().getSimpleName(), topic);
        send(topic, event, Map.of());
    }

    private ServiceBusSenderClient getOrCreateSender(String destination) {
        return senderCache.computeIfAbsent(destination, name -> {
            // In production, use connection string from Azure Key Vault or environment
            if (connectionString == null || connectionString.isEmpty()) {
                throw new IllegalStateException("Azure Service Bus connection string not configured. Set azure.servicebus.connection-string");
            }
            // Note: This is a simplified implementation. In production, use Spring Cloud Azure for production.
            throw new UnsupportedOperationException("Azure Service Bus sender creation requires additional setup. Use Spring Cloud Azure for production.");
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
}
