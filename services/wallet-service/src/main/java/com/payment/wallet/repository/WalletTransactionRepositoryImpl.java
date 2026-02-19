package com.payment.wallet.repository;

import com.payment.wallet.domain.WalletTransaction;
import com.payment.wallet.repository.WalletTransactionRepository;
import com.payment.wallet.repository.WalletTransactionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of WalletTransactionRepository.
 */
@Repository
@RequiredArgsConstructor
public class WalletTransactionRepositoryImpl implements WalletTransactionRepository {

    private final WalletTransactionJpaRepository jpaRepository;

    @Override
    public WalletTransaction save(WalletTransaction transaction) {
        return jpaRepository.save(transaction);
    }

    @Override
    public Optional<WalletTransaction> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(UUID walletId, int limit) {
        return jpaRepository.findByWalletIdOrderByCreatedAtDesc(walletId).stream()
                .limit(limit)
                .toList();
    }

    @Override
    public Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.findByIdempotencyKey(idempotencyKey);
    }

    @Override
    public boolean existsByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.existsByIdempotencyKey(idempotencyKey);
    }
}
