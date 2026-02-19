package com.payment.identity.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event published when a user is created.
 */
public class UserCreatedEvent {
    
    private final String eventId;
    private final String userId;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final Instant occurredAt;

    public UserCreatedEvent(String userId, String email, String firstName, String lastName) {
        this.eventId = UUID.randomUUID().toString();
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Instant getOccurredAt() { return occurredAt; }
}
