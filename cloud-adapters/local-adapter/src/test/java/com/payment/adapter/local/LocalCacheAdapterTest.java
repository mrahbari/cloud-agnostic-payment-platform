package com.payment.adapter.local;

import com.payment.common.port.out.CachePort;
import com.payment.adapter.local.cache.LocalCacheAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LocalCacheAdapter.
 */
@SpringBootTest
@ActiveProfiles("local")
class LocalCacheAdapterTest {

    @Autowired
    private CachePort cachePort;

    @BeforeEach
    void setUp() {
        if (cachePort instanceof LocalCacheAdapter) {
            ((LocalCacheAdapter) cachePort).clear();
        }
    }

    @Test
    void shouldSetAndGetCacheValue() {
        cachePort.set("test.key", "test-value", Duration.ofMinutes(5));
        Optional<String> value = cachePort.getString("test.key");
        assertTrue(value.isPresent());
        assertEquals("test-value", value.get());
    }

    @Test
    void shouldReturnEmptyForNonExistentKey() {
        Optional<String> value = cachePort.getString("non.existent.key");
        assertFalse(value.isPresent());
    }

    @Test
    void shouldCheckIfExists() {
        cachePort.set("test.key", "value", Duration.ofMinutes(5));
        assertTrue(cachePort.exists("test.key"));
        assertFalse(cachePort.exists("non.existent.key"));
    }

    @Test
    void shouldSetIfAbsent() {
        boolean first = cachePort.setIfAbsent("test.new.key", "value1", Duration.ofMinutes(5));
        boolean second = cachePort.setIfAbsent("test.new.key", "value2", Duration.ofMinutes(5));
        
        assertTrue(first);
        assertFalse(second);
        
        Optional<String> value = cachePort.getString("test.new.key");
        assertTrue(value.isPresent());
        assertEquals("value1", value.get());
    }

    @Test
    void shouldDeleteValue() {
        cachePort.set("test.key", "value", Duration.ofMinutes(5));
        assertTrue(cachePort.exists("test.key"));
        
        cachePort.delete("test.key");
        assertFalse(cachePort.exists("test.key"));
    }
}
