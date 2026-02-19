package com.payment.wallet.dto;

import com.payment.wallet.domain.WalletStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for wallet data.
 */
@Data
@Builder
public class WalletResponse {

    private UUID id;
    private UUID userId;
    private String currency;
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private BigDecimal pendingBalance;
    private WalletStatus status;
    private Instant createdAt;
}
