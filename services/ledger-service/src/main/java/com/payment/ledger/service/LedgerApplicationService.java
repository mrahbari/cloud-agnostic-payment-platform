package com.payment.ledger.service;

import com.payment.ledger.service.LedgerUseCase;
import com.payment.ledger.repository.DomainEventPublisher;
import com.payment.ledger.domain.Account;
import com.payment.ledger.domain.JournalEntry;
import com.payment.ledger.domain.JournalEntryLine;
import com.payment.ledger.repository.AccountRepository;
import com.payment.ledger.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LedgerApplicationService implements LedgerUseCase {

    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public Account createAccount(String accountNumber, String accountName,
                                 com.payment.ledger.domain.AccountType accountType, Currency currency) {
        log.info("Creating account: {} - {}", accountNumber, accountName);

        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Account number already exists: " + accountNumber);
        }

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountName(accountName)
                .accountType(accountType)
                .currency(currency)
                .build();

        return accountRepository.save(account);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> getAccountById(UUID accountId) {
        return accountRepository.findById(accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    @Override
    public JournalEntry createDoubleEntry(UUID debitAccountId, UUID creditAccountId,
                                          BigDecimal amount, Currency currency,
                                          String entryType, UUID referenceId,
                                          String referenceType, String description,
                                          String createdBy) {
        log.info("Creating double-entry journal: debit={}, credit={}, amount={}", 
                debitAccountId, creditAccountId, amount);

        Account debitAccount = accountRepository.findById(debitAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Debit account not found"));
        Account creditAccount = accountRepository.findById(creditAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Credit account not found"));

        String entryNumber = "JE-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
        JournalEntry entry = JournalEntry.builder()
                .entryNumber(entryNumber)
                .entryDate(Instant.now())
                .entryType(entryType)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .description(description)
                .createdBy(createdBy)
                .build();

        JournalEntry savedEntry = journalEntryRepository.save(entry);

        JournalEntryLine debitLine = JournalEntryLine.builder()
                .journalEntryId(savedEntry.getId())
                .accountId(debitAccountId)
                .lineNumber(1)
                .debitAmount(amount)
                .creditAmount(BigDecimal.ZERO)
                .currency(currency)
                .description("Dr: " + description)
                .build();

        JournalEntryLine creditLine = JournalEntryLine.builder()
                .journalEntryId(savedEntry.getId())
                .accountId(creditAccountId)
                .lineNumber(2)
                .debitAmount(BigDecimal.ZERO)
                .creditAmount(amount)
                .currency(currency)
                .description("Cr: " + description)
                .build();

        journalEntryRepository.saveLine(debitLine);
        journalEntryRepository.saveLine(creditLine);

        debitAccount.credit(amount);
        creditAccount.debit(amount);
        accountRepository.save(debitAccount);
        accountRepository.save(creditAccount);

        savedEntry.post();
        journalEntryRepository.save(savedEntry);

        log.info("Created journal entry {} for amount {}", entryNumber, amount);
        return savedEntry;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JournalEntry> getJournalEntryById(UUID entryId) {
        return journalEntryRepository.findById(entryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalEntryLine> getJournalEntryLines(UUID entryId) {
        return journalEntryRepository.findLinesByEntryId(entryId);
    }

    @Override
    public JournalEntry reverseEntry(UUID entryId, String reason, String createdBy) {
        JournalEntry originalEntry = journalEntryRepository.findById(entryId)
                .orElseThrow(() -> new IllegalArgumentException("Journal entry not found"));

        if (originalEntry.getStatus() != JournalEntry.JournalEntryStatus.POSTED) {
            throw new IllegalStateException("Only POSTED entries can be reversed");
        }

        List<JournalEntryLine> originalLines = journalEntryRepository.findLinesByEntryId(entryId);

        String entryNumber = "JE-REV-" + System.currentTimeMillis();
        JournalEntry reverseEntry = JournalEntry.builder()
                .entryNumber(entryNumber)
                .entryDate(Instant.now())
                .entryType(originalEntry.getEntryType())
                .referenceId(originalEntry.getReferenceId())
                .referenceType(originalEntry.getReferenceType())
                .description("Reversal: " + reason)
                .createdBy(createdBy)
                .build();

        JournalEntry savedReverseEntry = journalEntryRepository.save(reverseEntry);

        for (JournalEntryLine line : originalLines) {
            JournalEntryLine reverseLine = JournalEntryLine.builder()
                    .journalEntryId(savedReverseEntry.getId())
                    .accountId(line.getAccountId())
                    .lineNumber(line.getLineNumber())
                    .debitAmount(line.getCreditAmount())
                    .creditAmount(line.getDebitAmount())
                    .currency(line.getCurrency())
                    .description("Reversal of line " + line.getLineNumber())
                    .build();
            journalEntryRepository.saveLine(reverseLine);
        }

        originalEntry.reverse();
        journalEntryRepository.save(originalEntry);

        log.info("Reversed journal entry {} with new entry {}", entryId, savedReverseEntry.getId());
        return savedReverseEntry;
    }
}
