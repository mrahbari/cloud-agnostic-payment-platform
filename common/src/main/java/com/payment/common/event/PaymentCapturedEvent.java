package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentCapturedEvent extends DomainEvent {
    private String paymentId;
    private String captureId;
    private BigDecimal amount;
    private Currency currency;
    private String capturedBy;

    public PaymentCapturedEvent() { super(); }

    public PaymentCapturedEvent(String paymentId, String captureId,
                                BigDecimal amount, Currency currency, String capturedBy) {
        super("PAYMENT_CAPTURED", paymentId, "Payment", "payment-service");
        this.paymentId = paymentId;
        this.captureId = captureId;
        this.amount = amount;
        this.currency = currency;
        this.capturedBy = capturedBy;
    }
}
