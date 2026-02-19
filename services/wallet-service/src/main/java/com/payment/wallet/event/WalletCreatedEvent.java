package com.payment.wallet.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Domain event published when a wallet is created.
 */
public class WalletCreatedEvent {
    
    private final String eventId;
    private final String walletId;
    private final String userId;
    private final Currency currency;
    private final BigDecimal initialBalance;
    private final Instant occurredAt;

    public WalletCreatedEvent(String walletId, String userId, Currency currency, BigDecimal initialBalance) {
        this.eventId = UUID.randomUUID().toString();
        this.walletId = walletId;
        this.userId = userId;
        this.currency = currency;
        this.initialBalance = initialBalance;
        this.occurredAt = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getWalletId() { return walletId; }
    public String getUserId() { return userId; }
    public Currency getCurrency() { return currency; }
    public BigDecimal getInitialBalance() { return initialBalance; }
    public Instant getOccurredAt() { return occurredAt; }
}
