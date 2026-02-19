package com.payment.payment.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

public class PaymentRefundedEvent {
    private final String eventId;
    private final String paymentId;
    private final String refundId;
    private final BigDecimal amount;
    private final Currency currency;
    private final String reason;
    private final Instant occurredAt;

    public PaymentRefundedEvent(String paymentId, String refundId,
                                BigDecimal amount, Currency currency, String reason) {
        this.eventId = UUID.randomUUID().toString();
        this.paymentId = paymentId;
        this.refundId = refundId;
        this.amount = amount;
        this.currency = currency;
        this.reason = reason;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getRefundId() { return refundId; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public String getReason() { return reason; }
    public Instant getOccurredAt() { return occurredAt; }
}
