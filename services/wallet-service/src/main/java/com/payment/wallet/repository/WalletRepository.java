package com.payment.wallet.repository;

import com.payment.wallet.domain.Wallet;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Wallet aggregate.
 */
public interface WalletRepository {
    
    Wallet save(Wallet wallet);
    
    Optional<Wallet> findById(UUID id);
    
    Optional<Wallet> findByIdForUpdate(UUID id);
    
    Optional<Wallet> findByUserId(UUID userId);
    
    Optional<Wallet> findByUserIdAndCurrency(UUID userId, java.util.Currency currency);
    
    boolean existsByUserId(UUID userId);
    
    void delete(Wallet wallet);
}
