package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

@Data
@EqualsAndHashCode(callSuper = true)
public class WalletCreatedEvent extends DomainEvent {
    private String walletId;
    private String userId;
    private Currency currency;
    private BigDecimal initialBalance;

    public WalletCreatedEvent() { super(); }

    public WalletCreatedEvent(String walletId, String userId,
                              Currency currency, BigDecimal initialBalance) {
        super("WALLET_CREATED", walletId, "Wallet", "wallet-service");
        this.walletId = walletId;
        this.userId = userId;
        this.currency = currency;
        this.initialBalance = initialBalance;
    }
}
