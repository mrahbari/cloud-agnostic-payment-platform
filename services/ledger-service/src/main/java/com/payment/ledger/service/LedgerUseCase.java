package com.payment.ledger.service;

import com.payment.ledger.domain.Account;
import com.payment.ledger.domain.JournalEntry;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Ledger use case interface (Inbound Port).
 */
public interface LedgerUseCase {
    
    Account createAccount(String accountNumber, String accountName, 
                         com.payment.ledger.domain.AccountType accountType, Currency currency);
    
    Optional<Account> getAccountById(UUID accountId);
    
    Optional<Account> getAccountByAccountNumber(String accountNumber);
    
    JournalEntry createDoubleEntry(UUID debitAccountId, UUID creditAccountId,
                                   BigDecimal amount, Currency currency,
                                   String entryType, UUID referenceId,
                                   String referenceType, String description,
                                   String createdBy);
    
    Optional<JournalEntry> getJournalEntryById(UUID entryId);
    
    List<com.payment.ledger.domain.JournalEntryLine> getJournalEntryLines(UUID entryId);
    
    JournalEntry reverseEntry(UUID entryId, String reason, String createdBy);
}
