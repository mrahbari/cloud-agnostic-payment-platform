package com.payment.payment.event;

import java.time.Instant;
import java.util.UUID;

public class PaymentFailedEvent {
    private final String eventId;
    private final String paymentId;
    private final String failureCode;
    private final String failureReason;
    private final Instant occurredAt;

    public PaymentFailedEvent(String paymentId, String failureCode, String failureReason) {
        this.eventId = UUID.randomUUID().toString();
        this.paymentId = paymentId;
        this.failureCode = failureCode;
        this.failureReason = failureReason;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getFailureCode() { return failureCode; }
    public String getFailureReason() { return failureReason; }
    public Instant getOccurredAt() { return occurredAt; }
}
