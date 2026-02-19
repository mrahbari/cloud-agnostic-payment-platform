package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentRefundedEvent extends DomainEvent {
    private String paymentId;
    private String refundId;
    private BigDecimal refundAmount;
    private Currency currency;
    private String reason;
    private String refundedBy;

    public PaymentRefundedEvent() { super(); }

    public PaymentRefundedEvent(String paymentId, String refundId,
                                BigDecimal refundAmount, Currency currency,
                                String reason, String refundedBy) {
        super("PAYMENT_REFUNDED", paymentId, "Payment", "payment-service");
        this.paymentId = paymentId;
        this.refundId = refundId;
        this.refundAmount = refundAmount;
        this.currency = currency;
        this.reason = reason;
        this.refundedBy = refundedBy;
    }
}
