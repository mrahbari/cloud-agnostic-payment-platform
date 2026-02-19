package com.payment.wallet.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for wallet transactions.
 */
@Data
@Builder
public class TransactionResponse {

    private UUID id;
    private UUID walletId;
    private String transactionType;
    private BigDecimal amount;
    private String currency;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private UUID referenceId;
    private String referenceType;
    private String description;
    private Instant createdAt;
}
