package com.payment.adapter.gcp.observability;

import com.google.cloud.monitoring.v3.MetricServiceClient;
import com.google.cloud.monitoring.v3.MetricServiceSettings;
import com.google.monitoring.v3.ProjectName;
import com.payment.common.port.out.ObservabilityPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * GCP Cloud Monitoring implementation of ObservabilityPort.
 */
@Component
@Profile("gcp")
@Slf4j
public class GcpObservabilityAdapter implements ObservabilityPort {

    private final Map<String, Counter> counterCache = new ConcurrentHashMap<>();
    private final Map<String, Timer> timerCache = new ConcurrentHashMap<>();
    private final String projectId;

    public GcpObservabilityAdapter(@Value("${gcp.project-id:default-project}") String projectId) {
        this.projectId = projectId;
    }

    @Override
    public void recordMetric(String name, double value, Map<String, String> tags) {
        log.debug("Recording metric to GCP Cloud Monitoring: {} = {}", name, value);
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
    }

    @Override
    public <T> T timed(String name, Supplier<T> operation) {
        String key = name + "_timer";
        Timer timer = timerCache.computeIfAbsent(key, k ->
            Timer.builder(name)
                    .register(Metrics.globalRegistry)
        );
        return timer.record(operation);
    }

    @Override
    public void addLogDimension(String key, String value) {
        log.debug("Adding log dimension: {} = {}", key, value);
    }

    @Override
    public void recordError(Throwable throwable, String message) {
        log.error("Recording error: {}", message, throwable);
        incrementCounter("errors", Map.of("message", message));
    }

    @Override
    public void recordEvent(String eventName, Map<String, String> properties) {
        log.debug("Recording event: {} with properties: {}", eventName, properties);
        incrementCounter("custom_events", Map.of("event", eventName));
    }

    private List<io.micrometer.core.instrument.Tag> toMicrometerTags(Map<String, String> tags) {
        List<io.micrometer.core.instrument.Tag> tagList = new ArrayList<>();
        tags.forEach((key, value) ->
            tagList.add(io.micrometer.core.instrument.Tag.of(key, value))
        );
        return tagList;
    }
}
