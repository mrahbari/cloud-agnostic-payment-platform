package com.payment.risk.repository;

public interface DomainEventPublisher {
    void publish(Object event);
    void publishAll(Object... events);
}
