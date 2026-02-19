package com.payment.adapter.local.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.payment.common.port.out.CachePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Local Caffeine-based implementation of CachePort.
 * Uses in-memory caching for local development when Redis is not available.
 */
@Component
@Profile("local")
@Slf4j
public class LocalCacheAdapter implements CachePort {

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final Cache<String, Object> caffeineCache;

    @Value("${local.cache.max-size:1000}")
    private int maxSize;

    @Value("${local.cache.ttl-minutes:60}")
    private int defaultTtlMinutes;

    public LocalCacheAdapter() {
        this.caffeineCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(60, TimeUnit.MINUTES)
                .build();
    }

    @PostConstruct
    public void init() {
        log.info("Initialized local Caffeine cache with max size: {} and default TTL: {} minutes", 
                maxSize, defaultTtlMinutes);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        log.debug("Getting value from local cache for key: {}", key);
        
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        
        if (entry.isExpired()) {
            cache.remove(key);
            return Optional.empty();
        }
        
        Object value = entry.value;
        if (value == null) {
            return Optional.empty();
        }
        
        if (type.isInstance(value)) {
            return Optional.of((T) value);
        }
        
        return Optional.empty();
    }

    @Override
    public void set(String key, Object value, Duration ttl) {
        log.debug("Setting value in local cache for key: {} with TTL: {}", key, ttl);
        cache.put(key, new CacheEntry(value, ttl));
        caffeineCache.put(key, value);
    }

    @Override
    public void delete(String key) {
        log.debug("Deleting value from local cache for key: {}", key);
        cache.remove(key);
        caffeineCache.invalidate(key);
    }

    @Override
    public boolean exists(String key) {
        log.debug("Checking if key exists in local cache: {}", key);
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            cache.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        log.debug("Setting value if absent in local cache for key: {}", key);
        CacheEntry existing = cache.get(key);
        if (existing != null && !existing.isExpired()) {
            return false;
        }
        cache.put(key, new CacheEntry(value, ttl));
        return true;
    }

    @Override
    public Optional<String> getString(String key) {
        return get(key, String.class);
    }

    @Override
    public void setString(String key, String value, Duration ttl) {
        set(key, value, ttl);
    }

    /**
     * Clear all cached entries (for testing).
     */
    public void clear() {
        cache.clear();
        caffeineCache.invalidateAll();
        log.info("Cleared local cache");
    }

    /**
     * Get cache statistics (for monitoring).
     */
    public int size() {
        return (int) cache.values().stream().filter(e -> !e.isExpired()).count();
    }

    private static class CacheEntry {
        private final Object value;
        private final long expiresAt;

        public CacheEntry(Object value, Duration ttl) {
            this.value = value;
            this.expiresAt = System.currentTimeMillis() + ttl.toMillis();
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }
}
