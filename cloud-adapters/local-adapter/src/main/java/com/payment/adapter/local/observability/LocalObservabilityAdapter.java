package com.payment.adapter.local.observability;

import com.payment.common.port.out.ObservabilityPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Local SLF4J/Micrometer implementation of ObservabilityPort.
 * Logs metrics to console and uses Micrometer for local monitoring.
 */
@Component
@Profile("local")
@Slf4j
public class LocalObservabilityAdapter implements ObservabilityPort {

    private final Map<String, Counter> counterCache = new ConcurrentHashMap<>();
    private final Map<String, Timer> timerCache = new ConcurrentHashMap<>();

    @Override
    public void recordMetric(String name, double value, Map<String, String> tags) {
        log.info("📊 Metric: {} = {} [tags: {}]", name, value, formatTags(tags));
        DistributionSummary.builder(name)
                .tags(toMicrometerTags(tags))
                .register(Metrics.globalRegistry)
                .record(value);
    }

    @Override
    public void incrementCounter(String name, Map<String, String> tags) {
        String key = name + tags.hashCode();
        Counter counter = counterCache.computeIfAbsent(key, k ->
            Counter.builder(name)
                    .tags(toMicrometerTags(tags))
                    .register(Metrics.globalRegistry)
        );
        counter.increment();
        log.info("📈 Counter: {} [tags: {}]", name, formatTags(tags));
    }

    @Override
    public <T> T timed(String name, Supplier<T> operation) {
        String key = name + "_timer";
        Timer timer = timerCache.computeIfAbsent(key, k ->
            Timer.builder(name)
                    .register(Metrics.globalRegistry)
        );
        
        log.debug("⏱️  Starting timed operation: {}", name);
        long startTime = System.currentTimeMillis();
        try {
            T result = operation.get();
            long duration = System.currentTimeMillis() - startTime;
            log.info("⏱️  Completed timed operation: {} in {}ms", name, duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("⏱️  Failed timed operation: {} after {}ms", name, duration, e);
            throw e;
        }
    }

    @Override
    public void addLogDimension(String key, String value) {
        log.info("🏷️  Log dimension added: {} = {}", key, value);
        // For local development, we just log it
        // In production, this would be added to MDC or similar
    }

    @Override
    public void recordError(Throwable throwable, String message) {
        log.error("❌ Error recorded: {}", message, throwable);
        incrementCounter("errors", Map.of("message", message, "type", throwable.getClass().getSimpleName()));
    }

    @Override
    public void recordEvent(String eventName, Map<String, String> properties) {
        log.info("🎯 Event: {} [properties: {}]", eventName, formatTags(properties));
        incrementCounter("custom_events", Map.of("event", eventName));
    }

    private String formatTags(Map<String, String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        tags.forEach((k, v) -> {
            if (sb.length() > 0) sb.append(", ");
            sb.append(k).append("=").append(v);
        });
        return sb.toString();
    }

    private List<io.micrometer.core.instrument.Tag> toMicrometerTags(Map<String, String> tags) {
        List<io.micrometer.core.instrument.Tag> tagList = new ArrayList<>();
        tags.forEach((key, value) -> 
            tagList.add(io.micrometer.core.instrument.Tag.of(key, value))
        );
        return tagList;
    }
}
