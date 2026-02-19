package com.payment.payment.api;

import com.payment.common.dto.ApiResponse;
import com.payment.payment.dto.CreatePaymentRequest;
import com.payment.payment.dto.PaymentResponse;
import com.payment.payment.service.PaymentUseCase;
import com.payment.payment.domain.Payment;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

/**
 * REST Controller for payment operations.
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentUseCase paymentUseCase;

    /**
     * Create a new payment.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {
        
        Payment payment = paymentUseCase.createPayment(
                request.getPayerId(),
                request.getPayerWalletId(),
                request.getRecipientId(),
                request.getRecipientWalletId(),
                request.getAmount(),
                Currency.getInstance(request.getCurrency()),
                request.getDescription(),
                request.getIdempotencyKey()
        );

        return ResponseEntity.ok(ApiResponse.success("Payment created successfully", 
                mapToResponse(payment)));
    }

    /**
     * Get payment by ID.
     */
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isOwner(#paymentId)")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable UUID paymentId) {
        
        return paymentUseCase.getPaymentById(paymentId)
                .map(payment -> ResponseEntity.ok(ApiResponse.success(mapToResponse(payment))))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Authorize a payment.
     */
    @PostMapping("/{paymentId}/authorize")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> authorizePayment(
            @PathVariable UUID paymentId,
            @RequestParam String authorizationCode) {
        
        Payment payment = paymentUseCase.authorizePayment(paymentId, authorizationCode);
        return ResponseEntity.ok(ApiResponse.success("Payment authorized", mapToResponse(payment)));
    }

    /**
     * Capture an authorized payment.
     */
    @PostMapping("/{paymentId}/capture")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> capturePayment(
            @PathVariable UUID paymentId,
            @RequestParam @NumberFormat BigDecimal amount) {
        
        Payment payment = paymentUseCase.capturePayment(paymentId, amount);
        return ResponseEntity.ok(ApiResponse.success("Payment captured", mapToResponse(payment)));
    }

    /**
     * Refund a captured payment.
     */
    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable UUID paymentId,
            @RequestParam @NumberFormat BigDecimal amount,
            @RequestParam(required = false, defaultValue = "Customer request") String reason) {
        
        Payment payment = paymentUseCase.refundPayment(paymentId, amount, reason);
        return ResponseEntity.ok(ApiResponse.success("Payment refunded", mapToResponse(payment)));
    }

    /**
     * Cancel a pending payment.
     */
    @PostMapping("/{paymentId}/cancel")
    @PreAuthorize("hasRole('ADMIN') or @paymentSecurity.isOwner(#paymentId)")
    public ResponseEntity<ApiResponse<PaymentResponse>> cancelPayment(
            @PathVariable UUID paymentId) {
        
        Payment payment = paymentUseCase.cancelPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment cancelled", mapToResponse(payment)));
    }

    /**
     * Fail a payment.
     */
    @PostMapping("/{paymentId}/fail")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> failPayment(
            @PathVariable UUID paymentId,
            @RequestParam String failureCode,
            @RequestParam String failureReason) {
        
        Payment payment = paymentUseCase.failPayment(paymentId, failureCode, failureReason);
        return ResponseEntity.ok(ApiResponse.success("Payment failed", mapToResponse(payment)));
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .payerId(payment.getPayerId())
                .payerWalletId(payment.getPayerWalletId())
                .recipientId(payment.getRecipientId())
                .recipientWalletId(payment.getRecipientWalletId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency().getCurrencyCode())
                .status(payment.getStatus())
                .paymentType(payment.getPaymentType().name())
                .description(payment.getDescription())
                .idempotencyKey(payment.getIdempotencyKey())
                .authorizationCode(payment.getAuthorizationCode())
                .capturedAmount(payment.getCapturedAmount())
                .refundedAmount(payment.getRefundedAmount())
                .failureCode(payment.getFailureCode())
                .failureReason(payment.getFailureReason())
                .riskScore(payment.getRiskScore())
                .createdAt(payment.getCreatedAt())
                .authorizedAt(payment.getAuthorizedAt())
                .capturedAt(payment.getCapturedAt())
                .build();
    }
}
