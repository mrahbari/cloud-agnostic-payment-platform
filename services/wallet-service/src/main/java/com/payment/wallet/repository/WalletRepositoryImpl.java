package com.payment.wallet.repository;

import com.payment.wallet.domain.Wallet;
import com.payment.wallet.repository.WalletRepository;
import com.payment.wallet.repository.WalletJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of WalletRepository.
 */
@Repository
@RequiredArgsConstructor
public class WalletRepositoryImpl implements WalletRepository {

    private final WalletJpaRepository jpaRepository;

    @Override
    public Wallet save(Wallet wallet) {
        return jpaRepository.save(wallet);
    }

    @Override
    public Optional<Wallet> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(UUID id) {
        return jpaRepository.findByIdForUpdate(id);
    }

    @Override
    public Optional<Wallet> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId);
    }

    @Override
    public Optional<Wallet> findByUserIdAndCurrency(UUID userId, Currency currency) {
        return jpaRepository.findByUserIdAndCurrencyForUpdate(userId, currency);
    }

    @Override
    public boolean existsByUserId(UUID userId) {
        return jpaRepository.existsByUserId(userId);
    }

    @Override
    public void delete(Wallet wallet) {
        jpaRepository.delete(wallet);
    }
}
