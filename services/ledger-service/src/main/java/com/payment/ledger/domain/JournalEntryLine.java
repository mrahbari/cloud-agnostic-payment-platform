package com.payment.ledger.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

/**
 * Journal Entry Line entity for debits and credits.
 */
@Entity
@Table(name = "journal_entry_lines", indexes = {
        @Index(name = "idx_jel_entry", columnList = "journal_entry_id"),
        @Index(name = "idx_jel_account", columnList = "account_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JournalEntryLine {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "journal_entry_id", nullable = false)
    private UUID journalEntryId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "debit_amount", precision = 19, scale = 2)
    private BigDecimal debitAmount;

    @Column(name = "credit_amount", precision = 19, scale = 2)
    private BigDecimal creditAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    @Column(length = 500)
    private String description;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    public JournalEntryLine(UUID journalEntryId, UUID accountId, Integer lineNumber,
                            BigDecimal debitAmount, BigDecimal creditAmount,
                            Currency currency, String description) {
        this.id = UUID.randomUUID();
        this.journalEntryId = journalEntryId;
        this.accountId = accountId;
        this.lineNumber = lineNumber;
        this.debitAmount = debitAmount != null ? debitAmount : BigDecimal.ZERO;
        this.creditAmount = creditAmount != null ? creditAmount : BigDecimal.ZERO;
        this.currency = currency;
        this.description = description;
        
        // Ensure only one of debit or credit is set
        if (this.debitAmount.compareTo(BigDecimal.ZERO) > 0 && 
            this.creditAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("Line cannot have both debit and credit");
        }
    }

    public boolean isDebit() {
        return this.debitAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isCredit() {
        return this.creditAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal getAmount() {
        return isDebit() ? this.debitAmount : this.creditAmount;
    }
}
