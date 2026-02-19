package com.payment.ledger.repository;

import com.payment.ledger.domain.Account;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Account aggregate.
 */
public interface AccountRepository {
    Account save(Account account);
    Optional<Account> findById(UUID id);
    Optional<Account> findByAccountNumber(String accountNumber);
    boolean existsByAccountNumber(String accountNumber);
    void delete(Account account);
}
