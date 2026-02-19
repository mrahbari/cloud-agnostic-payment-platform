package com.payment.wallet.repository;

/**
 * Domain event publisher interface (Outbound Port).
 */
public interface DomainEventPublisher {
    void publish(Object event);
    void publishAll(Object... events);
}
