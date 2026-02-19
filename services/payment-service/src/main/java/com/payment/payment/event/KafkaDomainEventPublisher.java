package com.payment.payment.event;

import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessagingPort;
import com.payment.payment.repository.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Messaging-based implementation of DomainEventPublisher.
 * Publishes domain events using the MessagingPort abstraction.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaDomainEventPublisher implements DomainEventPublisher {

    private final MessagingPort messagingPort;

    @Override
    public void publish(Object event) {
        log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
        if (event instanceof DomainEvent) {
            messagingPort.publishEvent((DomainEvent) event);
        } else {
            messagingPort.send(getTopicForEvent(event), event);
        }
    }

    @Override
    public void publishAll(Object... events) {
        for (Object event : events) {
            publish(event);
        }
    }

    private String getTopicForEvent(Object event) {
        String eventType = event.getClass().getSimpleName();
        if (eventType.contains("Payment")) {
            return "payment.events";
        }
        return "domain.events";
    }
}
