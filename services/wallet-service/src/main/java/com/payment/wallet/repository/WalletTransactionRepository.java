package com.payment.wallet.repository;

import com.payment.wallet.domain.WalletTransaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for WalletTransaction aggregate.
 */
public interface WalletTransactionRepository {
    
    WalletTransaction save(WalletTransaction transaction);
    
    Optional<WalletTransaction> findById(UUID id);
    
    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(UUID walletId, int limit);
    
    Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey);
    
    boolean existsByIdempotencyKey(String idempotencyKey);
}
