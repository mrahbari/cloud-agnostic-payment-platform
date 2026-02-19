package com.payment.identity.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event published when a user is verified.
 */
public class UserVerifiedEvent {
    
    private final String eventId;
    private final String userId;
    private final String kycLevel;
    private final String verifiedBy;
    private final Instant occurredAt;

    public UserVerifiedEvent(String userId, String kycLevel, String verifiedBy) {
        this.eventId = UUID.randomUUID().toString();
        this.userId = userId;
        this.kycLevel = kycLevel;
        this.verifiedBy = verifiedBy;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getUserId() { return userId; }
    public String getKycLevel() { return kycLevel; }
    public String getVerifiedBy() { return verifiedBy; }
    public Instant getOccurredAt() { return occurredAt; }
}
