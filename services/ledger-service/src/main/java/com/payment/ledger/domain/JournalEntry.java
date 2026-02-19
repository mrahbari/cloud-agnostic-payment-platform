package com.payment.ledger.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Journal Entry entity for double-entry accounting.
 */
@Entity
@Table(name = "journal_entries", indexes = {
        @Index(name = "idx_je_entry_number", columnList = "entry_number"),
        @Index(name = "idx_je_entry_date", columnList = "entry_date DESC"),
        @Index(name = "idx_je_reference", columnList = "reference_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntry {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "entry_number", nullable = false, unique = true, length = 50)
    private String entryNumber;

    @Column(name = "entry_date", nullable = false)
    private Instant entryDate;

    @Column(name = "entry_type", nullable = false, length = 50)
    private String entryType;

    @Column(name = "reference_id", columnDefinition = "UUID")
    private UUID referenceId;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JournalEntryStatus status;

    @Column(name = "posted_at")
    private Instant postedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Builder
    public JournalEntry(String entryNumber, Instant entryDate, String entryType,
                        UUID referenceId, String referenceType, String description,
                        String createdBy) {
        this.id = UUID.randomUUID();
        this.entryNumber = entryNumber;
        this.entryDate = entryDate;
        this.entryType = entryType;
        this.referenceId = referenceId;
        this.referenceType = referenceType;
        this.description = description;
        this.status = JournalEntryStatus.PENDING;
        this.createdBy = createdBy;
    }

    public void post() {
        this.status = JournalEntryStatus.POSTED;
        this.postedAt = Instant.now();
    }

    public void cancel() {
        if (this.status == JournalEntryStatus.PENDING) {
            this.status = JournalEntryStatus.CANCELLED;
        }
    }

    public void reverse() {
        this.status = JournalEntryStatus.REVERSED;
    }

    public enum JournalEntryStatus {
        PENDING,
        POSTED,
        REVERSED,
        CANCELLED
    }
}
