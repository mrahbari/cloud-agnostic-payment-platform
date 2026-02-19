package com.payment.payment.repository;

import com.payment.payment.domain.Payment;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Payment aggregate.
 * Defines the contract for payment persistence operations.
 */
public interface PaymentRepository {
    
    /**
     * Save a payment entity.
     * @param payment The payment to save
     * @return The saved payment with generated ID
     */
    Payment save(Payment payment);
    
    /**
     * Find payment by ID.
     * @param id The payment ID
     * @return Optional containing the payment if found
     */
    Optional<Payment> findById(UUID id);
    
    /**
     * Find payment by ID with pessimistic lock.
     * @param id The payment ID
     * @return Optional containing the payment if found
     */
    Optional<Payment> findByIdForUpdate(UUID id);
    
    /**
     * Find payment by idempotency key.
     * @param idempotencyKey The idempotency key
     * @return Optional containing the payment if found
     */
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    
    /**
     * Check if payment exists by idempotency key.
     * @param idempotencyKey The idempotency key
     * @return true if exists
     */
    boolean existsByIdempotencyKey(String idempotencyKey);
    
    /**
     * Delete a payment.
     * @param payment The payment to delete
     */
    void delete(Payment payment);
}
