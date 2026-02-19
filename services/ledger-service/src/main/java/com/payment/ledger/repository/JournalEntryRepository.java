package com.payment.ledger.repository;

import com.payment.ledger.domain.JournalEntry;
import com.payment.ledger.domain.JournalEntryLine;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for JournalEntry aggregate.
 */
public interface JournalEntryRepository {
    JournalEntry save(JournalEntry entry);
    Optional<JournalEntry> findById(UUID id);
    Optional<JournalEntry> findByEntryNumber(String entryNumber);
    List<JournalEntryLine> findLinesByEntryId(UUID entryId);
    void saveLine(JournalEntryLine line);
}
