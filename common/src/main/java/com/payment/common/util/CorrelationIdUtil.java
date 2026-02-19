package com.payment.common.util;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Utility for managing correlation IDs across service boundaries.
 * Essential for distributed tracing and debugging.
 */
@Component
public class CorrelationIdUtil {

    private static final String CORRELATION_ID_KEY = "correlationId";

    /**
     * Generates a new correlation ID and sets it in MDC.
     * @return The generated correlation ID
     */
    public String generateAndSet() {
        String correlationId = UUID.randomUUID().toString();
        MDC.put(CORRELATION_ID_KEY, correlationId);
        return correlationId;
    }

    /**
     * Sets the correlation ID in MDC.
     * @param correlationId The correlation ID to set
     */
    public void set(String correlationId) {
        MDC.put(CORRELATION_ID_KEY, correlationId);
    }

    /**
     * Gets the current correlation ID from MDC.
     * @return The current correlation ID or null if not set
     */
    public String get() {
        return MDC.get(CORRELATION_ID_KEY);
    }

    /**
     * Clears the correlation ID from MDC.
     */
    public void clear() {
        MDC.remove(CORRELATION_ID_KEY);
    }

    /**
     * Executes a runnable with a specific correlation ID.
     * @param correlationId The correlation ID to use
     * @param runnable The task to execute
     */
    public void executeWithCorrelationId(String correlationId, Runnable runnable) {
        String previousId = get();
        try {
            set(correlationId);
            runnable.run();
        } finally {
            if (previousId != null) {
                set(previousId);
            } else {
                clear();
            }
        }
    }
}
