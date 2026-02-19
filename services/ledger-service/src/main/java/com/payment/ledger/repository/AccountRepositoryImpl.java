package com.payment.ledger.repository;

import com.payment.ledger.domain.Account;
import com.payment.ledger.repository.AccountRepository;
import com.payment.ledger.repository.AccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {
    private final AccountJpaRepository jpaRepository;
    @Override public Account save(Account account) { return jpaRepository.save(account); }
    @Override public Optional<Account> findById(UUID id) { return jpaRepository.findById(id); }
    @Override public Optional<Account> findByAccountNumber(String accountNumber) { return jpaRepository.findByAccountNumber(accountNumber); }
    @Override public boolean existsByAccountNumber(String accountNumber) { return jpaRepository.existsByAccountNumber(accountNumber); }
    @Override public void delete(Account account) { jpaRepository.delete(account); }
}
