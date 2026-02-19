package com.payment.ledger.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for journal entry data.
 */
@Data
@Builder
public class JournalEntryResponse {

    private UUID id;
    private String entryNumber;
    private String entryType;
    private String status;
    private String description;
    private Instant createdAt;
}
