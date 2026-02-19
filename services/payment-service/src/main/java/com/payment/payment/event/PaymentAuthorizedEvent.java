package com.payment.payment.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

public class PaymentAuthorizedEvent {
    private final String eventId;
    private final String paymentId;
    private final String authorizationId;
    private final BigDecimal amount;
    private final Currency currency;
    private final String authorizationCode;
    private final Instant occurredAt;

    public PaymentAuthorizedEvent(String paymentId, String authorizationId,
                                  BigDecimal amount, Currency currency, String authorizationCode) {
        this.eventId = UUID.randomUUID().toString();
        this.paymentId = paymentId;
        this.authorizationId = authorizationId;
        this.amount = amount;
        this.currency = currency;
        this.authorizationCode = authorizationCode;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getAuthorizationId() { return authorizationId; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public String getAuthorizationCode() { return authorizationCode; }
    public Instant getOccurredAt() { return occurredAt; }
}
