package com.payment.wallet.repository;

import java.time.Duration;
import java.util.Optional;

/**
 * Idempotency key repository interface (Outbound Port).
 */
public interface IdempotencyKeyRepository {
    
    boolean tryAcquire(String key, String value);
    
    boolean exists(String key);
    
    Optional<String> get(String key);
    
    void storeResponse(String key, Object response, Duration ttl);
    
    void delete(String key);
}
