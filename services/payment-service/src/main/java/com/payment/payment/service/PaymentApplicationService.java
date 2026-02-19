package com.payment.payment.service;

import com.payment.common.exception.DuplicateTransactionException;
import com.payment.common.exception.ResourceNotFoundException;
import com.payment.payment.service.PaymentUseCase;
import com.payment.payment.repository.DomainEventPublisher;
import com.payment.payment.repository.IdempotencyKeyRepository;
import com.payment.payment.domain.Payment;
import com.payment.payment.domain.PaymentStatus;
import com.payment.payment.domain.PaymentType;
import com.payment.payment.event.PaymentCreatedEvent;
import com.payment.payment.event.PaymentAuthorizedEvent;
import com.payment.payment.event.PaymentCapturedEvent;
import com.payment.payment.event.PaymentRefundedEvent;
import com.payment.payment.event.PaymentFailedEvent;
import com.payment.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/**
 * Payment application service implementation.
 * Implements the PaymentUseCase interface.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentApplicationService implements PaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Payment createPayment(UUID payerId, UUID payerWalletId,
                                  UUID recipientId, UUID recipientWalletId,
                                  BigDecimal amount, Currency currency,
                                  String description, String idempotencyKey) {
        log.info("Creating payment from {} to {} for amount {}", 
                payerId, recipientId, amount);

        validateIdempotency(idempotencyKey);

        Payment payment = Payment.builder()
                .payerId(payerId)
                .payerWalletId(payerWalletId)
                .recipientId(recipientId)
                .recipientWalletId(recipientWalletId)
                .amount(amount)
                .currency(currency)
                .paymentType(PaymentType.TRANSFER)
                .description(description)
                .idempotencyKey(idempotencyKey)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        if (idempotencyKey != null) {
            idempotencyKeyRepository.tryAcquire(idempotencyKey, savedPayment.getId().toString());
        }

        PaymentCreatedEvent event = new PaymentCreatedEvent(
                savedPayment.getId().toString(),
                payerId.toString(),
                payerWalletId.toString(),
                amount,
                currency,
                recipientId.toString(),
                recipientWalletId.toString(),
                description,
                idempotencyKey
        );

        domainEventPublisher.publish(event);
        log.info("Published PaymentCreatedEvent for payment: {}", savedPayment.getId());

        return savedPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentById(UUID paymentId) {
        return paymentRepository.findById(paymentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentByIdempotencyKey(String idempotencyKey) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey);
    }

    @Override
    public Payment authorizePayment(UUID paymentId, String authorizationCode) {
        log.info("Authorizing payment: {}", paymentId);

        Payment payment = loadPaymentForUpdate(paymentId);
        payment.authorize(authorizationCode);
        Payment savedPayment = paymentRepository.save(payment);

        PaymentAuthorizedEvent event = new PaymentAuthorizedEvent(
                paymentId.toString(),
                UUID.randomUUID().toString(),
                payment.getAmount(),
                payment.getCurrency(),
                authorizationCode
        );

        domainEventPublisher.publish(event);
        log.info("Published PaymentAuthorizedEvent for payment: {}", paymentId);

        return savedPayment;
    }

    @Override
    public Payment capturePayment(UUID paymentId, BigDecimal amount) {
        log.info("Capturing payment: {} with amount: {}", paymentId, amount);

        Payment payment = loadPaymentForUpdate(paymentId);
        payment.capture(amount);
        Payment savedPayment = paymentRepository.save(payment);

        PaymentCapturedEvent event = new PaymentCapturedEvent(
                paymentId.toString(),
                UUID.randomUUID().toString(),
                amount,
                payment.getCurrency()
        );

        domainEventPublisher.publish(event);
        log.info("Published PaymentCapturedEvent for payment: {}", paymentId);

        return savedPayment;
    }

    @Override
    public Payment refundPayment(UUID paymentId, BigDecimal amount, String reason) {
        log.info("Refunding payment: {} with amount: {}", paymentId, amount);

        Payment payment = loadPaymentForUpdate(paymentId);
        payment.refund(amount, reason);
        Payment savedPayment = paymentRepository.save(payment);

        PaymentRefundedEvent event = new PaymentRefundedEvent(
                paymentId.toString(),
                UUID.randomUUID().toString(),
                amount,
                payment.getCurrency(),
                reason
        );

        domainEventPublisher.publish(event);
        log.info("Published PaymentRefundedEvent for payment: {}", paymentId);

        return savedPayment;
    }

    @Override
    public Payment cancelPayment(UUID paymentId) {
        log.info("Cancelling payment: {}", paymentId);

        Payment payment = loadPaymentForUpdate(paymentId);
        payment.cancel();
        return paymentRepository.save(payment);
    }

    @Override
    public Payment failPayment(UUID paymentId, String failureCode, String failureReason) {
        log.info("Failing payment: {} with code: {}", paymentId, failureCode);

        Payment payment = loadPaymentForUpdate(paymentId);
        payment.fail(failureCode, failureReason);
        Payment savedPayment = paymentRepository.save(payment);

        PaymentFailedEvent event = new PaymentFailedEvent(
                paymentId.toString(),
                failureCode,
                failureReason
        );

        domainEventPublisher.publish(event);
        log.info("Published PaymentFailedEvent for payment: {}", paymentId);

        return savedPayment;
    }

    @Override
    public Payment setRiskScore(UUID paymentId, Integer riskScore) {
        Payment payment = loadPaymentForUpdate(paymentId);
        payment.setRiskScore(riskScore);
        return paymentRepository.save(payment);
    }

    private Payment loadPaymentForUpdate(UUID paymentId) {
        return paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId.toString()));
    }

    private void validateIdempotency(String idempotencyKey) {
        if (idempotencyKey != null && idempotencyKeyRepository.exists(idempotencyKey)) {
            throw new DuplicateTransactionException(idempotencyKey);
        }
    }
}
