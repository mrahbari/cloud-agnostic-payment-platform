package com.payment.wallet.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Wallet transaction entity.
 * Records all balance-affecting transactions.
 */
@Entity
@Table(name = "wallet_transactions", indexes = {
        @Index(name = "idx_wallet_tx_wallet_id", columnList = "wallet_id"),
        @Index(name = "idx_wallet_tx_type", columnList = "transaction_type"),
        @Index(name = "idx_wallet_tx_created_at", columnList = "created_at DESC"),
        @Index(name = "idx_wallet_tx_reference", columnList = "reference_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WalletTransaction {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(name = "balance_before", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(length = 500)
    private String description;

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    public WalletTransaction(UUID walletId, TransactionType transactionType,
                             BigDecimal amount, Currency currency,
                             BigDecimal balanceBefore, BigDecimal balanceAfter,
                             UUID referenceId, String referenceType,
                             String description, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.walletId = walletId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.currency = currency;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.referenceId = referenceId;
        this.referenceType = referenceType;
        this.description = description;
        this.idempotencyKey = idempotencyKey;
    }

    public enum TransactionType {
        CREDIT,
        DEBIT,
        HOLD,
        RELEASE,
        ADJUSTMENT
    }
}
