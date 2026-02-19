package com.payment.payment.repository;

import com.payment.common.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;

/**
 * Cache-based implementation of IdempotencyKeyRepository.
 * Uses the CachePort abstraction for cloud-agnostic caching.
 */
@Repository
@RequiredArgsConstructor
public class RedisIdempotencyKeyRepository implements IdempotencyKeyRepository {

    private static final String KEY_PREFIX = "payment:idempotency:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    private final CachePort cachePort;

    @Override
    public boolean tryAcquire(String key, String value) {
        String cacheKey = KEY_PREFIX + key;
        return cachePort.setIfAbsent(cacheKey, value, DEFAULT_TTL);
    }

    @Override
    public boolean exists(String key) {
        String cacheKey = KEY_PREFIX + key;
        return cachePort.exists(cacheKey);
    }

    @Override
    public Optional<String> get(String key) {
        String cacheKey = KEY_PREFIX + key;
        return cachePort.getString(cacheKey);
    }

    @Override
    public void storeResponse(String key, Object response, Duration ttl) {
        String cacheKey = KEY_PREFIX + key;
        cachePort.set(cacheKey, response, ttl);
    }

    @Override
    public void delete(String key) {
        String cacheKey = KEY_PREFIX + key;
        cachePort.delete(cacheKey);
    }
}
