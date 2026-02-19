package com.payment.payment.service;

import com.payment.payment.domain.Payment;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/**
 * Payment service interface (Inbound Port).
 * Defines the use cases for payment operations.
 */
public interface PaymentUseCase {
    
    /**
     * Create a new payment.
     */
    Payment createPayment(UUID payerId, UUID payerWalletId,
                         UUID recipientId, UUID recipientWalletId,
                         BigDecimal amount, Currency currency,
                         String description, String idempotencyKey);
    
    /**
     * Authorize a payment.
     */
    Payment authorizePayment(UUID paymentId, String authorizationCode);
    
    /**
     * Capture an authorized payment.
     */
    Payment capturePayment(UUID paymentId, BigDecimal amount);
    
    /**
     * Refund a captured payment.
     */
    Payment refundPayment(UUID paymentId, BigDecimal amount, String reason);
    
    /**
     * Cancel a pending payment.
     */
    Payment cancelPayment(UUID paymentId);
    
    /**
     * Fail a payment.
     */
    Payment failPayment(UUID paymentId, String failureCode, String failureReason);
    
    /**
     * Get payment by ID.
     */
    Optional<Payment> getPaymentById(UUID paymentId);
    
    /**
     * Get payment by idempotency key.
     */
    Optional<Payment> getPaymentByIdempotencyKey(String idempotencyKey);
    
    /**
     * Set risk score for payment.
     */
    Payment setRiskScore(UUID paymentId, Integer riskScore);
}
