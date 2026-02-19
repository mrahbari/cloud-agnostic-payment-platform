package com.payment.payment.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Payment aggregate root.
 * Represents a payment transaction in the system.
 */
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payments_payer", columnList = "payer_id"),
        @Index(name = "idx_payments_recipient", columnList = "recipient_id"),
        @Index(name = "idx_payments_status", columnList = "status"),
        @Index(name = "idx_payments_created_at", columnList = "created_at DESC"),
        @Index(name = "idx_payments_idempotency", columnList = "idempotency_key")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "payer_id", nullable = false)
    private UUID payerId;

    @Column(name = "payer_wallet_id", nullable = false)
    private UUID payerWalletId;

    @Column(name = "recipient_id", nullable = false)
    private UUID recipientId;

    @Column(name = "recipient_wallet_id", nullable = false)
    private UUID recipientWalletId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 20)
    private PaymentType paymentType;

    @Column(length = 500)
    private String description;

    @Column(name = "idempotency_key", length = 100, unique = true)
    private String idempotencyKey;

    @Column(name = "authorization_code", length = 50)
    private String authorizationCode;

    @Column(name = "captured_amount", precision = 19, scale = 2)
    private BigDecimal capturedAmount;

    @Column(name = "refunded_amount", precision = 19, scale = 2)
    private BigDecimal refundedAmount;

    @Column(name = "failure_code", length = 50)
    private String failureCode;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "authorized_at")
    private Instant authorizedAt;

    @Column(name = "captured_at")
    private Instant capturedAt;

    @Builder
    public Payment(UUID payerId, UUID payerWalletId, UUID recipientId, UUID recipientWalletId,
                   BigDecimal amount, Currency currency, PaymentType paymentType,
                   String description, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.payerId = payerId;
        this.payerWalletId = payerWalletId;
        this.recipientId = recipientId;
        this.recipientWalletId = recipientWalletId;
        this.amount = amount;
        this.currency = currency;
        this.status = PaymentStatus.PENDING;
        this.paymentType = paymentType;
        this.description = description;
        this.idempotencyKey = idempotencyKey;
        this.capturedAmount = BigDecimal.ZERO;
        this.refundedAmount = BigDecimal.ZERO;
    }

    /**
     * Authorize the payment.
     */
    public void authorize(String authorizationCode) {
        validateStatusForAuthorization();
        this.status = PaymentStatus.AUTHORIZED;
        this.authorizationCode = authorizationCode;
        this.authorizedAt = Instant.now();
        this.expiresAt = Instant.now().plusSeconds(604800); // 7 days
    }

    /**
     * Capture the authorized payment.
     */
    public void capture(BigDecimal amount) {
        validateStatusForCapture();
        validateCaptureAmount(amount);
        
        this.capturedAmount = this.capturedAmount.add(amount);
        if (this.capturedAmount.compareTo(this.amount) >= 0) {
            this.status = PaymentStatus.CAPTURED;
        }
        this.capturedAt = Instant.now();
    }

    /**
     * Refund the captured payment.
     */
    public void refund(BigDecimal amount, String reason) {
        validateStatusForRefund();
        validateRefundAmount(amount);
        
        this.refundedAmount = this.refundedAmount.add(amount);
        if (this.refundedAmount.compareTo(this.capturedAmount) >= 0) {
            this.status = PaymentStatus.REFUNDED;
        } else if (this.refundedAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.status = PaymentStatus.PARTIALLY_REFUNDED;
        }
    }

    /**
     * Fail the payment.
     */
    public void fail(String failureCode, String failureReason) {
        this.status = PaymentStatus.FAILED;
        this.failureCode = failureCode;
        this.failureReason = failureReason;
    }

    /**
     * Cancel the payment.
     */
    public void cancel() {
        if (this.status == PaymentStatus.PENDING) {
            this.status = PaymentStatus.CANCELLED;
        }
    }

    /**
     * Set risk score.
     */
    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    /**
     * Add metadata.
     */
    public void addMetadata(String metadata) {
        this.metadata = metadata;
    }

    private void validateStatusForAuthorization() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment can only be authorized when PENDING");
        }
    }

    private void validateStatusForCapture() {
        if (this.status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException("Payment must be AUTHORIZED to capture");
        }
    }

    private void validateCaptureAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Capture amount must be positive");
        }
        if (this.capturedAmount.add(amount).compareTo(this.amount) > 0) {
            throw new IllegalArgumentException("Capture amount exceeds authorized amount");
        }
    }

    private void validateStatusForRefund() {
        if (this.status != PaymentStatus.CAPTURED && 
            this.status != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new IllegalStateException("Payment must be CAPTURED to refund");
        }
    }

    private void validateRefundAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        if (this.refundedAmount.add(amount).compareTo(this.capturedAmount) > 0) {
            throw new IllegalArgumentException("Refund amount exceeds captured amount");
        }
    }

    public boolean isAuthorized() {
        return this.status == PaymentStatus.AUTHORIZED;
    }

    public boolean isCaptured() {
        return this.status == PaymentStatus.CAPTURED;
    }

    public boolean isRefunded() {
        return this.status == PaymentStatus.REFUNDED;
    }

    public boolean isFailed() {
        return this.status == PaymentStatus.FAILED;
    }

    public BigDecimal getRemainingAmount() {
        return this.amount.subtract(this.capturedAmount);
    }

    public BigDecimal getRefundableAmount() {
        return this.capturedAmount.subtract(this.refundedAmount);
    }
}
