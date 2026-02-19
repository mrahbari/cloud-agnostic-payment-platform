package com.payment.wallet.repository;

import com.payment.wallet.domain.Wallet;
import com.payment.wallet.domain.WalletStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Wallet aggregate.
 */
@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {

    Optional<Wallet> findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.userId = :userId AND w.currency = :currency")
    Optional<Wallet> findByUserIdAndCurrencyForUpdate(UUID userId, java.util.Currency currency);

    @Lock(LockModeType.OPTIMISTIC)
    Optional<Wallet> findByIdForUpdate(UUID id);

    boolean existsByUserId(UUID userId);
}
