package com.payment.payment.dto;

import com.payment.payment.domain.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Response DTO for payment data.
 */
@Data
@Builder
public class PaymentResponse {

    private UUID id;
    private UUID payerId;
    private UUID payerWalletId;
    private UUID recipientId;
    private UUID recipientWalletId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String paymentType;
    private String description;
    private String idempotencyKey;
    private String authorizationCode;
    private BigDecimal capturedAmount;
    private BigDecimal refundedAmount;
    private String failureCode;
    private String failureReason;
    private Integer riskScore;
    private Instant createdAt;
    private Instant authorizedAt;
    private Instant capturedAt;

    public BigDecimal getRemainingAmount() {
        return amount != null && capturedAmount != null ? 
                amount.subtract(capturedAmount) : null;
    }

    public BigDecimal getRefundableAmount() {
        return capturedAmount != null && refundedAmount != null ? 
                capturedAmount.subtract(refundedAmount) : null;
    }
}
