package com.payment.wallet.service;

import com.payment.wallet.domain.Wallet;
import com.payment.wallet.domain.WalletTransaction;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Wallet use case interface (Inbound Port).
 */
public interface WalletUseCase {
    
    Wallet createWallet(UUID userId, Currency currency);
    
    Optional<Wallet> getWalletByUserId(UUID userId);
    
    WalletTransaction creditWallet(UUID walletId, BigDecimal amount, String idempotencyKey,
                                   String description, UUID referenceId, String referenceType);
    
    WalletTransaction debitWallet(UUID walletId, BigDecimal amount, String idempotencyKey,
                                  String description, UUID referenceId, String referenceType);
    
    WalletTransaction holdFunds(UUID walletId, BigDecimal amount, String idempotencyKey,
                                String description, UUID referenceId);
    
    WalletTransaction releaseHold(UUID walletId, BigDecimal amount, UUID referenceId);
    
    List<WalletTransaction> getTransactionHistory(UUID walletId, int limit);
}
