package com.payment.wallet.repository;

import com.payment.wallet.domain.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for WalletTransaction.
 */
@Repository
public interface WalletTransactionJpaRepository extends JpaRepository<WalletTransaction, UUID> {

    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(UUID walletId);

    boolean existsByIdempotencyKey(String idempotencyKey);
    
    java.util.Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey);
}
