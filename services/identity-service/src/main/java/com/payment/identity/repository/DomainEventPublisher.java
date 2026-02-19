package com.payment.identity.repository;

/**
 * Domain event publisher interface (Outbound Port).
 */
public interface DomainEventPublisher {
    void publish(Object event);
    void publishAll(Object... events);
}
