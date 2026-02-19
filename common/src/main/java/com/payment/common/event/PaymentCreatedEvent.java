package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Event published when a new payment is created.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentCreatedEvent extends DomainEvent {

    private String paymentId;
    private String userId;
    private String walletId;
    private BigDecimal amount;
    private Currency currency;
    private String recipientId;
    private String recipientWalletId;
    private String description;
    private String idempotencyKey;
    private PaymentMethod paymentMethod;

    public PaymentCreatedEvent() {
        super();
    }

    public PaymentCreatedEvent(String paymentId, String userId, String walletId,
                               BigDecimal amount, Currency currency, String recipientId,
                               String recipientWalletId, String description, String idempotencyKey,
                               PaymentMethod paymentMethod) {
        super("PAYMENT_CREATED", paymentId, "Payment", "payment-service");
        this.paymentId = paymentId;
        this.userId = userId;
        this.walletId = walletId;
        this.amount = amount;
        this.currency = currency;
        this.recipientId = recipientId;
        this.recipientWalletId = recipientWalletId;
        this.description = description;
        this.idempotencyKey = idempotencyKey;
        this.paymentMethod = paymentMethod;
    }

    public enum PaymentMethod {
        WALLET_BALANCE,
        BANK_TRANSFER,
        CARD,
        EXTERNAL
    }
}
