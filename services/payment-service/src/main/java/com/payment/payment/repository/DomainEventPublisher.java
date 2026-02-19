package com.payment.payment.repository;

/**
 * Event publisher interface (Outbound Port).
 * Defines the contract for publishing domain events.
 */
public interface DomainEventPublisher {
    
    /**
     * Publish a domain event.
     * @param event The event to publish
     */
    void publish(Object event);
    
    /**
     * Publish multiple domain events atomically.
     * @param events The events to publish
     */
    void publishAll(Object... events);
}
