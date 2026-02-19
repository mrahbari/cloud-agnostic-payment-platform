package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentFailedEvent extends DomainEvent {
    private String paymentId;
    private String failureCode;
    private String failureReason;
    private FailureType failureType;

    public PaymentFailedEvent() { super(); }

    public PaymentFailedEvent(String paymentId, String failureCode,
                              String failureReason, FailureType failureType) {
        super("PAYMENT_FAILED", paymentId, "Payment", "payment-service");
        this.paymentId = paymentId;
        this.failureCode = failureCode;
        this.failureReason = failureReason;
        this.failureType = failureType;
    }

    public enum FailureType {
        INSUFFICIENT_FUNDS,
        FRAUD_DETECTED,
        VALIDATION_ERROR,
        SYSTEM_ERROR,
        TIMEOUT,
        EXTERNAL_PROVIDER_ERROR
    }
}
