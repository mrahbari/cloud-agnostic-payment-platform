package com.payment.identity.event;

import com.payment.common.event.DomainEvent;
import com.payment.common.port.out.MessagingPort;
import com.payment.identity.repository.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Messaging-based implementation of DomainEventPublisher.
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
            messagingPort.send("user.events", event);
        }
    }

    @Override
    public void publishAll(Object... events) {
        for (Object event : events) {
            publish(event);
        }
    }
}
