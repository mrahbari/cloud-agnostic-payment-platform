package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FraudDetectedEvent extends DomainEvent {
    private String transactionId;
    private String userId;
    private FraudRule triggeredRule;
    private Integer riskScore;
    private String reason;
    private Action action;

    public FraudDetectedEvent() { super(); }

    public FraudDetectedEvent(String transactionId, String userId,
                              FraudRule triggeredRule, Integer riskScore,
                              String reason, Action action) {
        super("FRAUD_DETECTED", transactionId, "Transaction", "risk-service");
        this.transactionId = transactionId;
        this.userId = userId;
        this.triggeredRule = triggeredRule;
        this.riskScore = riskScore;
        this.reason = reason;
        this.action = action;
    }

    public enum FraudRule {
        VELOCITY_CHECK,
        AMOUNT_THRESHOLD,
        GEOLOCATION_MISMATCH,
        DEVICE_FINGERPRINT,
        BLACKLIST_CHECK,
        BEHAVIORAL_ANALYSIS
    }

    public enum Action {
        BLOCK,
        FLAG_FOR_REVIEW,
        ALLOW_WITH_MONITORING
    }
}
