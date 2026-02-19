package com.payment.ledger.repository;

public interface DomainEventPublisher {
    void publish(Object event);
    void publishAll(Object... events);
}
