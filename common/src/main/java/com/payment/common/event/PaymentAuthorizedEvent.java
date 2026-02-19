package com.payment.common.event;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Currency;

/**
 * Event published when a payment is authorized.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentAuthorizedEvent extends DomainEvent {

    private String paymentId;
    private String authorizationId;
    private BigDecimal amount;
    private Currency currency;
    private String authorizedBy;
    private Long authorizationCode;

    public PaymentAuthorizedEvent() { super(); }

    public PaymentAuthorizedEvent(String paymentId, String authorizationId,
                                  BigDecimal amount, Currency currency,
                                  String authorizedBy, Long authorizationCode) {
        super("PAYMENT_AUTHORIZED", paymentId, "Payment", "payment-service");
        this.paymentId = paymentId;
        this.authorizationId = authorizationId;
        this.amount = amount;
        this.currency = currency;
        this.authorizedBy = authorizedBy;
        this.authorizationCode = authorizationCode;
    }
}
