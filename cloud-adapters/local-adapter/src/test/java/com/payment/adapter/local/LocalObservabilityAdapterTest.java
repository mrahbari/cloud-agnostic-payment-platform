package com.payment.adapter.local;

import com.payment.common.port.out.ObservabilityPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LocalObservabilityAdapter.
 */
@SpringBootTest
@ActiveProfiles("local")
class LocalObservabilityAdapterTest {

    @Autowired
    private ObservabilityPort observabilityPort;

    @Test
    void shouldRecordMetric() {
        assertDoesNotThrow(() -> 
            observabilityPort.recordMetric("test.metric", 42.0, Map.of("tag", "value"))
        );
    }

    @Test
    void shouldIncrementCounter() {
        assertDoesNotThrow(() -> 
            observabilityPort.incrementCounter("test.counter", Map.of("tag", "value"))
        );
    }

    @Test
    void shouldTimeOperation() {
        String result = observabilityPort.timed("test.timer", () -> "success");
        assertEquals("success", result);
    }

    @Test
    void shouldRecordError() {
        assertDoesNotThrow(() -> 
            observabilityPort.recordError(new RuntimeException("test error"), "Test error message")
        );
    }

    @Test
    void shouldRecordEvent() {
        assertDoesNotThrow(() -> 
            observabilityPort.recordEvent("test.event", Map.of("property", "value"))
        );
    }

    @Test
    void shouldAddLogDimension() {
        assertDoesNotThrow(() -> 
            observabilityPort.addLogDimension("test.dimension", "value")
        );
    }
}
