package com.payment.payment.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Domain event published when a payment is created.
 */
public class PaymentCreatedEvent {
    
    private final String eventId;
    private final String paymentId;
    private final String payerId;
    private final String payerWalletId;
    private final String recipientId;
    private final String recipientWalletId;
    private final BigDecimal amount;
    private final Currency currency;
    private final String description;
    private final String idempotencyKey;
    private final Instant occurredAt;

    public PaymentCreatedEvent(String paymentId, String payerId, String payerWalletId,
                               BigDecimal amount, Currency currency, String recipientId,
                               String recipientWalletId, String description, String idempotencyKey) {
        this.eventId = UUID.randomUUID().toString();
        this.paymentId = paymentId;
        this.payerId = payerId;
        this.payerWalletId = payerWalletId;
        this.recipientId = recipientId;
        this.recipientWalletId = recipientWalletId;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.idempotencyKey = idempotencyKey;
        this.occurredAt = Instant.now();
    }

    // Getters
    public String getEventId() { return eventId; }
    public String getPaymentId() { return paymentId; }
    public String getPayerId() { return payerId; }
    public String getPayerWalletId() { return payerWalletId; }
    public String getRecipientId() { return recipientId; }
    public String getRecipientWalletId() { return recipientWalletId; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public String getDescription() { return description; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Instant getOccurredAt() { return occurredAt; }
}
