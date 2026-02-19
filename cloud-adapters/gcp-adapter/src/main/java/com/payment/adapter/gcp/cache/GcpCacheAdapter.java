package com.payment.adapter.gcp.cache;

import com.payment.common.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * GCP Memorystore (Redis) implementation of CachePort.
 * Uses the same Redis implementation as the default, but configured for Memorystore.
 */
@Component
@Profile("gcp")
@RequiredArgsConstructor
@Slf4j
public class GcpCacheAdapter implements CachePort {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        log.debug("Getting value from GCP Memorystore for key: {}", key);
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
        log.debug("Setting value in GCP Memorystore for key: {} with TTL: {}", key, ttl);
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public void delete(String key) {
        log.debug("Deleting value from GCP Memorystore for key: {}", key);
        redisTemplate.delete(key);
    }

    @Override
    public boolean exists(String key) {
        log.debug("Checking if key exists in GCP Memorystore: {}", key);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        log.debug("Setting value if absent in GCP Memorystore for key: {}", key);
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, ttl);
        return Boolean.TRUE.equals(result);
    }
}
