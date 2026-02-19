package com.payment.common.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.UUID;

/**
 * Base domain event for all events in the platform.
 * Follows the CloudEvents specification pattern.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "eventType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PaymentCreatedEvent.class, name = "PAYMENT_CREATED"),
        @JsonSubTypes.Type(value = PaymentAuthorizedEvent.class, name = "PAYMENT_AUTHORIZED"),
        @JsonSubTypes.Type(value = PaymentCapturedEvent.class, name = "PAYMENT_CAPTURED"),
        @JsonSubTypes.Type(value = PaymentRefundedEvent.class, name = "PAYMENT_REFUNDED"),
        @JsonSubTypes.Type(value = PaymentFailedEvent.class, name = "PAYMENT_FAILED"),
        @JsonSubTypes.Type(value = WalletCreatedEvent.class, name = "WALLET_CREATED"),
        @JsonSubTypes.Type(value = WalletCreditedEvent.class, name = "WALLET_CREDITED"),
        @JsonSubTypes.Type(value = WalletDebitedEvent.class, name = "WALLET_DEBITED"),
        @JsonSubTypes.Type(value = UserCreatedEvent.class, name = "USER_CREATED"),
        @JsonSubTypes.Type(value = UserVerifiedEvent.class, name = "USER_VERIFIED"),
        @JsonSubTypes.Type(value = FraudDetectedEvent.class, name = "FRAUD_DETECTED"),
        @JsonSubTypes.Type(value = NotificationEvent.class, name = "NOTIFICATION")
})
public abstract class DomainEvent {

    private String eventId;
    private String eventType;
    private String aggregateId;
    private String aggregateType;
    private Instant occurredAt;
    private String sourceService;
    private String correlationId;
    private String causationId;
    private Integer schemaVersion;

    protected DomainEvent() {
    }

    protected DomainEvent(String eventType, String aggregateId, String aggregateType, String sourceService) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.occurredAt = Instant.now();
        this.sourceService = sourceService;
        this.correlationId = UUID.randomUUID().toString();
        this.schemaVersion = 1;
    }

    // Getters and setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    
    public String getAggregateId() { return aggregateId; }
    public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }
    
    public String getAggregateType() { return aggregateType; }
    public void setAggregateType(String aggregateType) { this.aggregateType = aggregateType; }
    
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
    
    public String getSourceService() { return sourceService; }
    public void setSourceService(String sourceService) { this.sourceService = sourceService; }
    
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    
    public String getCausationId() { return causationId; }
    public void setCausationId(String causationId) { this.causationId = causationId; }
    
    public Integer getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(Integer schemaVersion) { this.schemaVersion = schemaVersion; }

    public DomainEvent withCorrelationId(String correlationId) {
        this.correlationId = correlationId;
        return this;
    }

    public DomainEvent withCausationId(String causationId) {
        this.causationId = causationId;
        return this;
    }
}
