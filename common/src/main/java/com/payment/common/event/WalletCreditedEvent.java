package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

@Data
@EqualsAndHashCode(callSuper = true)
public class WalletCreditedEvent extends DomainEvent {
    private String walletId;
    private String transactionId;
    private BigDecimal amount;
    private Currency currency;
    private String reason;
    private BigDecimal newBalance;

    public WalletCreditedEvent() { super(); }

    public WalletCreditedEvent(String walletId, String transactionId,
                               BigDecimal amount, Currency currency,
                               String reason, BigDecimal newBalance) {
        super("WALLET_CREDITED", walletId, "Wallet", "wallet-service");
        this.walletId = walletId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.reason = reason;
        this.newBalance = newBalance;
    }
}
