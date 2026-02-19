package com.payment.wallet.service;

import com.payment.common.exception.DuplicateTransactionException;
import com.payment.common.exception.InsufficientFundsException;
import com.payment.common.exception.ResourceNotFoundException;
import com.payment.wallet.service.WalletUseCase;
import com.payment.wallet.repository.DomainEventPublisher;
import com.payment.wallet.repository.IdempotencyKeyRepository;
import com.payment.wallet.domain.Wallet;
import com.payment.wallet.domain.WalletTransaction;
import com.payment.wallet.event.WalletCreatedEvent;
import com.payment.wallet.event.WalletCreditedEvent;
import com.payment.wallet.event.WalletDebitedEvent;
import com.payment.wallet.repository.WalletRepository;
import com.payment.wallet.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Wallet application service implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WalletApplicationService implements WalletUseCase {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Wallet createWallet(UUID userId, Currency currency) {
        log.info("Creating wallet for user: {} with currency: {}", userId, currency);

        if (walletRepository.existsByUserId(userId)) {
            throw new IllegalStateException("Wallet already exists for user: " + userId);
        }

        Wallet wallet = Wallet.builder()
                .userId(userId)
                .currency(currency)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);

        WalletCreatedEvent event = new WalletCreatedEvent(
                savedWallet.getId().toString(),
                userId.toString(),
                currency,
                BigDecimal.ZERO
        );

        domainEventPublisher.publish(event);
        log.info("Published WalletCreatedEvent for wallet: {}", savedWallet.getId());

        return savedWallet;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Wallet> getWalletByUserId(UUID userId) {
        return walletRepository.findByUserId(userId);
    }

    @Override
    public WalletTransaction creditWallet(UUID walletId, BigDecimal amount, String idempotencyKey,
                                          String description, UUID referenceId, String referenceType) {
        log.info("Crediting wallet: {} with amount: {}", walletId, amount);

        validateIdempotency(idempotencyKey);

        Wallet wallet = loadWalletForUpdate(walletId);

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.credit(amount);
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction(
                walletId,
                WalletTransaction.TransactionType.CREDIT,
                amount,
                wallet.getCurrency(),
                balanceBefore,
                wallet.getBalance(),
                referenceId,
                referenceType,
                description,
                idempotencyKey
        );

        transactionRepository.save(transaction);

        if (idempotencyKey != null) {
            idempotencyKeyRepository.tryAcquire(idempotencyKey, transaction.getId().toString());
        }

        WalletCreditedEvent event = new WalletCreditedEvent(
                walletId.toString(),
                transaction.getId().toString(),
                amount,
                wallet.getCurrency(),
                description,
                wallet.getBalance()
        );

        domainEventPublisher.publish(event);
        log.info("Published WalletCreditedEvent for transaction: {}", transaction.getId());

        return transaction;
    }

    @Override
    public WalletTransaction debitWallet(UUID walletId, BigDecimal amount, String idempotencyKey,
                                         String description, UUID referenceId, String referenceType) {
        log.info("Debiting wallet: {} with amount: {}", walletId, amount);

        validateIdempotency(idempotencyKey);

        Wallet wallet = loadWalletForUpdate(walletId);

        if (!wallet.hasSufficientFunds(amount)) {
            throw new InsufficientFundsException(
                    walletId.toString(),
                    amount.toString(),
                    wallet.getAvailableBalance().toString()
            );
        }

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.debit(amount);
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction(
                walletId,
                WalletTransaction.TransactionType.DEBIT,
                amount,
                wallet.getCurrency(),
                balanceBefore,
                wallet.getBalance(),
                referenceId,
                referenceType,
                description,
                idempotencyKey
        );

        transactionRepository.save(transaction);

        if (idempotencyKey != null) {
            idempotencyKeyRepository.tryAcquire(idempotencyKey, transaction.getId().toString());
        }

        WalletDebitedEvent event = new WalletDebitedEvent(
                walletId.toString(),
                transaction.getId().toString(),
                amount,
                wallet.getCurrency(),
                description,
                wallet.getBalance()
        );

        domainEventPublisher.publish(event);
        log.info("Published WalletDebitedEvent for transaction: {}", transaction.getId());

        return transaction;
    }

    @Override
    public WalletTransaction holdFunds(UUID walletId, BigDecimal amount, String idempotencyKey,
                                       String description, UUID referenceId) {
        log.info("Holding funds in wallet: {} with amount: {}", walletId, amount);

        Wallet wallet = loadWalletForUpdate(walletId);

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.hold(amount);
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction(
                walletId,
                WalletTransaction.TransactionType.HOLD,
                amount,
                wallet.getCurrency(),
                balanceBefore,
                wallet.getBalance(),
                referenceId,
                "PAYMENT_AUTHORIZATION",
                description,
                idempotencyKey
        );

        return transactionRepository.save(transaction);
    }

    @Override
    public WalletTransaction releaseHold(UUID walletId, BigDecimal amount, UUID referenceId) {
        log.info("Releasing hold in wallet: {} with amount: {}", walletId, amount);

        Wallet wallet = loadWalletForUpdate(walletId);

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.releaseHold(amount);
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction(
                walletId,
                WalletTransaction.TransactionType.RELEASE,
                amount,
                wallet.getCurrency(),
                balanceBefore,
                wallet.getBalance(),
                referenceId,
                "PAYMENT_AUTHORIZATION",
                "Release hold for reference: " + referenceId,
                null
        );

        return transactionRepository.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WalletTransaction> getTransactionHistory(UUID walletId, int limit) {
        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(walletId, limit);
    }

    private Wallet loadWalletForUpdate(UUID walletId) {
        return walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletId.toString()));
    }

    private void validateIdempotency(String idempotencyKey) {
        if (idempotencyKey != null && idempotencyKeyRepository.exists(idempotencyKey)) {
            throw new DuplicateTransactionException(idempotencyKey);
        }
    }
}
