package com.payment.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing idempotency keys using Redis.
 * Prevents duplicate transaction processing.
 */
@Component
@RequiredArgsConstructor
public class IdempotencyKeyService {

    private static final String IDEMPOTENCY_KEY_PREFIX = "idempotency:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Attempts to acquire an idempotency lock.
     * @param idempotencyKey The unique idempotency key
     * @param value The value to store (typically the request hash or ID)
     * @return true if lock acquired, false if key already exists
     */
    public boolean tryAcquire(String idempotencyKey, String value) {
        String key = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        Boolean setIfAbsent = redisTemplate.opsForValue()
                .setIfAbsent(key, value, DEFAULT_TTL);
        return Boolean.TRUE.equals(setIfAbsent);
    }

    /**
     * Checks if an idempotency key exists.
     * @param idempotencyKey The idempotency key to check
     * @return true if key exists, false otherwise
     */
    public boolean exists(String idempotencyKey) {
        String key = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * Gets the value associated with an idempotency key.
     * @param idempotencyKey The idempotency key
     * @return Optional containing the value if exists
     */
    public Optional<String> get(String idempotencyKey) {
        String key = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        Object value = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(value).map(Object::toString);
    }

    /**
     * Stores the response for an idempotency key.
     * @param idempotencyKey The idempotency key
     * @param response The response to cache
     * @param ttl Time to live for the cached response
     */
    public void storeResponse(String idempotencyKey, Object response, Duration ttl) {
        String key = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        redisTemplate.opsForValue().set(key, response, ttl);
    }

    /**
     * Deletes an idempotency key.
     * @param idempotencyKey The idempotency key to delete
     */
    public void delete(String idempotencyKey) {
        String key = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        redisTemplate.delete(key);
    }

    /**
     * Generates a new idempotency key.
     * @return A new UUID-based idempotency key
     */
    public String generateKey() {
        return UUID.randomUUID().toString();
    }

    /**
     * Creates a composite idempotency key from multiple parts.
     * @param parts Parts to combine
     * @return Composite key
     */
    public String createCompositeKey(String... parts) {
        return String.join(":", parts);
    }
}
