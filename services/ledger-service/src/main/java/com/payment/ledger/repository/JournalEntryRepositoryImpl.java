package com.payment.ledger.repository;

import com.payment.ledger.domain.JournalEntry;
import com.payment.ledger.domain.JournalEntryLine;
import com.payment.ledger.repository.JournalEntryRepository;
import com.payment.ledger.repository.JournalEntryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JournalEntryRepositoryImpl implements JournalEntryRepository {
    private final JournalEntryJpaRepository jpaRepository;
    @Override public JournalEntry save(JournalEntry entry) { return jpaRepository.save(entry); }
    @Override public Optional<JournalEntry> findById(UUID id) { return jpaRepository.findById(id); }
    @Override public Optional<JournalEntry> findByEntryNumber(String entryNumber) { return jpaRepository.findByEntryNumber(entryNumber); }
    @Override public List<JournalEntryLine> findLinesByEntryId(UUID entryId) { return jpaRepository.findLinesByEntryId(entryId); }
    @Override public void saveLine(JournalEntryLine line) { jpaRepository.save(line); }
}
