package com.payment.payment.repository;

import java.time.Duration;
import java.util.Optional;

/**
 * Idempotency key repository interface (Outbound Port).
 */
public interface IdempotencyKeyRepository {
    
    /**
     * Try to acquire an idempotency lock.
     * @param key The idempotency key
     * @param value The value to store
     * @return true if lock acquired
     */
    boolean tryAcquire(String key, String value);
    
    /**
     * Check if idempotency key exists.
     * @param key The idempotency key
     * @return true if exists
     */
    boolean exists(String key);
    
    /**
     * Get value for idempotency key.
     * @param key The idempotency key
     * @return Optional containing the value
     */
    Optional<String> get(String key);
    
    /**
     * Store response for idempotency key.
     * @param key The idempotency key
     * @param response The response to cache
     * @param ttl Time to live
     */
    void storeResponse(String key, Object response, Duration ttl);
    
    /**
     * Delete idempotency key.
     * @param key The idempotency key
     */
    void delete(String key);
}
