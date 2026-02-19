package com.payment.common.port.out;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Port for observability infrastructure across different cloud providers.
 * Implementations handle CloudWatch, GCP Cloud Monitoring, Azure Application Insights, or local logging.
 */
public interface ObservabilityPort {

    /**
     * Record a metric value.
     *
     * @param name the metric name
     * @param value the metric value
     * @param tags additional tags for the metric
     */
    void recordMetric(String name, double value, Map<String, String> tags);

    /**
     * Record a metric value without tags.
     *
     * @param name the metric name
     * @param value the metric value
     */
    default void recordMetric(String name, double value) {
        recordMetric(name, value, Map.of());
    }

    /**
     * Increment a counter.
     *
     * @param name the counter name
     * @param tags additional tags for the counter
     */
    void incrementCounter(String name, Map<String, String> tags);

    /**
     * Increment a counter by a specific amount.
     *
     * @param name the counter name
     * @param amount the amount to increment
     * @param tags additional tags for the counter
     */
    default void incrementCounter(String name, long amount, Map<String, String> tags) {
        for (int i = 0; i < amount; i++) {
            incrementCounter(name, tags);
        }
    }

    /**
     * Increment a counter without tags.
     *
     * @param name the counter name
     */
    default void incrementCounter(String name) {
        incrementCounter(name, Map.of());
    }

    /**
     * Record a timed operation.
     *
     * @param name the timer name
     * @param operation the operation to time
     * @param <T> the return type of the operation
     * @return the result of the operation
     */
    <T> T timed(String name, Supplier<T> operation);

    /**
     * Record a timed operation without return value.
     *
     * @param name the timer name
     * @param operation the operation to time
     */
    default void timed(String name, Runnable operation) {
        timed(name, () -> {
            operation.run();
            return null;
        });
    }

    /**
     * Add a custom dimension to logs (for correlation).
     *
     * @param key the dimension key
     * @param value the dimension value
     */
    void addLogDimension(String key, String value);

    /**
     * Record an error/exception.
     *
     * @param throwable the throwable to record
     * @param message additional context message
     */
    default void recordError(Throwable throwable, String message) {
        // No-op by default, implemented by adapters that support error tracking
    }

    /**
     * Create a custom event/trace.
     *
     * @param eventName the event name
     * @param properties additional properties
     */
    default void recordEvent(String eventName, Map<String, String> properties) {
        // No-op by default, implemented by adapters that support custom events
    }
}
