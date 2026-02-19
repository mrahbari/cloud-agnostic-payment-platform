package com.payment.common.infrastructure.cache;

import com.payment.common.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Redis-based implementation of CachePort.
 * This is the default cache implementation that works across all cloud providers.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisCacheAdapter implements CachePort {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        log.debug("Getting value from cache for key: {}", key);
        Object value = redisTemplate.opsForValue().get(key);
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
        log.debug("Setting value in cache for key: {} with TTL: {}", key, ttl);
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public void delete(String key) {
        log.debug("Deleting value from cache for key: {}", key);
        redisTemplate.delete(key);
    }

    @Override
    public boolean exists(String key) {
        log.debug("Checking if key exists in cache: {}", key);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        log.debug("Setting value if absent in cache for key: {}", key);
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, ttl);
        return Boolean.TRUE.equals(result);
    }

    @Override
    public Optional<String> getString(String key) {
        log.debug("Getting string value from cache for key: {}", key);
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof String) {
            return Optional.of((String) value);
        }
        return Optional.empty();
    }

    @Override
    public void setString(String key, String value, Duration ttl) {
        log.debug("Setting string value in cache for key: {}", key);
        redisTemplate.opsForValue().set(key, value, ttl);
    }
}
