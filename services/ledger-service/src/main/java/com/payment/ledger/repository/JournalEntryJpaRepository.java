package com.payment.ledger.repository;

import com.payment.ledger.domain.JournalEntry;
import com.payment.ledger.domain.JournalEntryLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for JournalEntry aggregate.
 */
@Repository
public interface JournalEntryJpaRepository extends JpaRepository<JournalEntry, UUID> {

    Optional<JournalEntry> findByEntryNumber(String entryNumber);

    @Query("SELECT jel FROM JournalEntryLine jel WHERE jel.journalEntryId = :entryId ORDER BY jel.lineNumber")
    List<JournalEntryLine> findLinesByEntryId(@Param("entryId") UUID entryId);

    default void save(JournalEntry entry, List<JournalEntryLine> lines) {
        save(entry);
        for (JournalEntryLine line : lines) {
            save(line);
        }
    }

    JournalEntry save(JournalEntry entry);

    JournalEntryLine save(JournalEntryLine line);
}
