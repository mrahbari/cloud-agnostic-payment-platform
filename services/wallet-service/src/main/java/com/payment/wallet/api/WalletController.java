package com.payment.wallet.api;

import com.payment.common.dto.ApiResponse;
import com.payment.wallet.dto.CreditWalletRequest;
import com.payment.wallet.dto.DebitWalletRequest;
import com.payment.wallet.dto.TransactionResponse;
import com.payment.wallet.dto.WalletResponse;
import com.payment.wallet.service.WalletUseCase;
import com.payment.wallet.domain.Wallet;
import com.payment.wallet.domain.WalletTransaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for wallet operations.
 */
@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletUseCase walletUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(
            @RequestParam UUID userId,
            @RequestParam(defaultValue = "USD") String currency) {
        
        Wallet wallet = walletUseCase.createWallet(userId, Currency.getInstance(currency));
        return ResponseEntity.ok(ApiResponse.success("Wallet created successfully", mapToResponse(wallet)));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @walletSecurity.isOwner(#userId)")
    public ResponseEntity<ApiResponse<WalletResponse>> getWalletByUserId(
            @PathVariable UUID userId) {
        
        return walletUseCase.getWalletByUserId(userId)
                .map(wallet -> ResponseEntity.ok(ApiResponse.success(mapToResponse(wallet))))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{walletId}/credit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TransactionResponse>> creditWallet(
            @PathVariable UUID walletId,
            @Valid @RequestBody CreditWalletRequest request) {
        
        WalletTransaction transaction = walletUseCase.creditWallet(
                walletId,
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getDescription(),
                request.getReferenceId(),
                request.getReferenceType()
        );

        return ResponseEntity.ok(ApiResponse.success("Wallet credited successfully", 
                mapToTransactionResponse(transaction)));
    }

    @PostMapping("/{walletId}/debit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TransactionResponse>> debitWallet(
            @PathVariable UUID walletId,
            @Valid @RequestBody DebitWalletRequest request) {
        
        WalletTransaction transaction = walletUseCase.debitWallet(
                walletId,
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getDescription(),
                request.getReferenceId(),
                request.getReferenceType()
        );

        return ResponseEntity.ok(ApiResponse.success("Wallet debited successfully", 
                mapToTransactionResponse(transaction)));
    }

    @GetMapping("/{walletId}/transactions")
    @PreAuthorize("hasRole('ADMIN') or @walletSecurity.isOwner(#walletId)")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionHistory(
            @PathVariable UUID walletId,
            @RequestParam(defaultValue = "50") int limit) {
        
        List<WalletTransaction> transactions = walletUseCase.getTransactionHistory(walletId, limit);
        List<TransactionResponse> response = transactions.stream()
                .map(this::mapToTransactionResponse)
                .toList();
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    private WalletResponse mapToResponse(Wallet wallet) {
        return WalletResponse.builder()
                .id(wallet.getId())
                .userId(wallet.getUserId())
                .currency(wallet.getCurrency().getCurrencyCode())
                .balance(wallet.getBalance())
                .availableBalance(wallet.getAvailableBalance())
                .pendingBalance(wallet.getPendingBalance())
                .status(wallet.getStatus())
                .createdAt(wallet.getCreatedAt())
                .build();
    }

    private TransactionResponse mapToTransactionResponse(WalletTransaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .walletId(transaction.getWalletId())
                .transactionType(transaction.getTransactionType().name())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency().getCurrencyCode())
                .balanceBefore(transaction.getBalanceBefore())
                .balanceAfter(transaction.getBalanceAfter())
                .referenceId(transaction.getReferenceId())
                .referenceType(transaction.getReferenceType())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
