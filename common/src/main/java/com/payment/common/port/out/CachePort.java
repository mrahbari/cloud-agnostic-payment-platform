package com.payment.common.port.out;

import java.time.Duration;
import java.util.Optional;

/**
 * Port for cache infrastructure across different cloud providers.
 * Implementations handle Redis (ElastiCache, Memorystore, Azure Cache), or local caching.
 */
public interface CachePort {

    /**
     * Get value from cache.
     *
     * @param key the cache key
     * @param type the target type for deserialization
     * @param <T> the target type
     * @return Optional containing the cached value if found
     */
    <T> Optional<T> get(String key, Class<T> type);

    /**
     * Set value with TTL.
     *
     * @param key the cache key
     * @param value the value to cache
     * @param ttl the time-to-live for the cached value
     */
    void set(String key, Object value, Duration ttl);

    /**
     * Delete from cache.
     *
     * @param key the cache key to delete
     */
    void delete(String key);

    /**
     * Check if key exists in cache.
     *
     * @param key the cache key
     * @return true if the key exists, false otherwise
     */
    boolean exists(String key);

    /**
     * Atomic set-if-absent operation (for locks/idempotency).
     *
     * @param key the cache key
     * @param value the value to set
     * @param ttl the time-to-live for the cached value
     * @return true if the value was set, false if it already existed
     */
    boolean setIfAbsent(String key, Object value, Duration ttl);

    /**
     * Set value without TTL (permanent until deleted).
     *
     * @param key the cache key
     * @param value the value to cache
     */
    default void set(String key, Object value) {
        set(key, value, Duration.ofDays(30));
    }

    /**
     * Get a string value from cache.
     *
     * @param key the cache key
     * @return Optional containing the cached string if found
     */
    default Optional<String> getString(String key) {
        return get(key, String.class);
    }

    /**
     * Set a string value with TTL.
     *
     * @param key the cache key
     * @param value the string value to cache
     * @param ttl the time-to-live
     */
    default void setString(String key, String value, Duration ttl) {
        set(key, value, ttl);
    }
}
