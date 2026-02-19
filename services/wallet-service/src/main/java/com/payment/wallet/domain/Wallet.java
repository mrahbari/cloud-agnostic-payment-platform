package com.payment.wallet.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Wallet aggregate root.
 * Represents a user's wallet with balance management.
 */
@Entity
@Table(name = "wallets", indexes = {
        @Index(name = "idx_wallets_user_id", columnList = "user_id"),
        @Index(name = "idx_wallets_currency", columnList = "currency"),
        @Index(name = "idx_wallets_status", columnList = "status")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Wallet {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "available_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal availableBalance;

    @Column(name = "pending_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal pendingBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WalletStatus status;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Builder
    public Wallet(UUID userId, Currency currency) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.currency = currency;
        this.balance = BigDecimal.ZERO;
        this.availableBalance = BigDecimal.ZERO;
        this.pendingBalance = BigDecimal.ZERO;
        this.status = WalletStatus.ACTIVE;
    }

    /**
     * Credit funds to the wallet.
     */
    public void credit(BigDecimal amount) {
        validateAmount(amount);
        this.balance = this.balance.add(amount);
        this.availableBalance = this.availableBalance.add(amount);
    }

    /**
     * Debit funds from the wallet.
     */
    public void debit(BigDecimal amount) {
        validateAmount(amount);
        if (this.availableBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient available balance");
        }
        this.balance = this.balance.subtract(amount);
        this.availableBalance = this.availableBalance.subtract(amount);
    }

    /**
     * Hold funds (move from available to pending).
     */
    public void hold(BigDecimal amount) {
        validateAmount(amount);
        if (this.availableBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient available balance for hold");
        }
        this.availableBalance = this.availableBalance.subtract(amount);
        this.pendingBalance = this.pendingBalance.add(amount);
    }

    /**
     * Release held funds.
     */
    public void releaseHold(BigDecimal amount) {
        validateAmount(amount);
        if (this.pendingBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient pending balance");
        }
        this.pendingBalance = this.pendingBalance.subtract(amount);
        this.availableBalance = this.availableBalance.add(amount);
    }

    /**
     * Complete a hold (deduct from pending).
     */
    public void completeHold(BigDecimal amount) {
        validateAmount(amount);
        if (this.pendingBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient pending balance");
        }
        this.pendingBalance = this.pendingBalance.subtract(amount);
    }

    public void activate() {
        this.status = WalletStatus.ACTIVE;
    }

    public void freeze(String reason) {
        this.status = WalletStatus.FROZEN;
    }

    public void close() {
        if (this.balance.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Cannot close wallet with non-zero balance");
        }
        this.status = WalletStatus.CLOSED;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public boolean hasSufficientFunds(BigDecimal amount) {
        return this.availableBalance.compareTo(amount) >= 0;
    }
}
