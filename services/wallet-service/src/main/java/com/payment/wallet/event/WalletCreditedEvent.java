package com.payment.wallet.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Domain event published when a wallet is credited.
 */
public class WalletCreditedEvent {
    
    private final String eventId;
    private final String walletId;
    private final String transactionId;
    private final BigDecimal amount;
    private final Currency currency;
    private final String reason;
    private final BigDecimal newBalance;
    private final Instant occurredAt;

    public WalletCreditedEvent(String walletId, String transactionId, BigDecimal amount,
                               Currency currency, String reason, BigDecimal newBalance) {
        this.eventId = UUID.randomUUID().toString();
        this.walletId = walletId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.reason = reason;
        this.newBalance = newBalance;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getWalletId() { return walletId; }
    public String getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public String getReason() { return reason; }
    public BigDecimal getNewBalance() { return newBalance; }
    public Instant getOccurredAt() { return occurredAt; }
}
