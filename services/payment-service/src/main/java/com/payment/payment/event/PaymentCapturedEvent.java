package com.payment.payment.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

public class PaymentCapturedEvent {
    private final String eventId;
    private final String paymentId;
    private final String captureId;
    private final BigDecimal amount;
    private final Currency currency;
    private final Instant occurredAt;

    public PaymentCapturedEvent(String paymentId, String captureId,
                                BigDecimal amount, Currency currency) {
        this.eventId = UUID.randomUUID().toString();
        this.paymentId = paymentId;
        this.captureId = captureId;
        this.amount = amount;
        this.currency = currency;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getCaptureId() { return captureId; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public Instant getOccurredAt() { return occurredAt; }
}
