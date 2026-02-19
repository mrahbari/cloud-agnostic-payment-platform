package com.payment.ledger.api;

import com.payment.common.dto.ApiResponse;
import com.payment.ledger.dto.AccountResponse;
import com.payment.ledger.dto.JournalEntryResponse;
import com.payment.ledger.service.LedgerUseCase;
import com.payment.ledger.domain.Account;
import com.payment.ledger.domain.JournalEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.NumberFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

/**
 * REST Controller for ledger operations.
 */
@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerUseCase ledgerUseCase;

    @PostMapping("/accounts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
            @RequestParam String accountNumber,
            @RequestParam String accountName,
            @RequestParam com.payment.ledger.domain.AccountType accountType,
            @RequestParam String currency) {
        
        Account account = ledgerUseCase.createAccount(
                accountNumber, accountName, accountType, Currency.getInstance(currency));
        return ResponseEntity.ok(ApiResponse.success("Account created", mapToResponse(account)));
    }

    @GetMapping("/accounts/{accountId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(
            @PathVariable UUID accountId) {
        
        return ledgerUseCase.getAccountById(accountId)
                .map(account -> ResponseEntity.ok(ApiResponse.success(mapToResponse(account))))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/entries/double-entry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<JournalEntryResponse>> createDoubleEntry(
            @RequestParam UUID debitAccountId,
            @RequestParam UUID creditAccountId,
            @RequestParam @NumberFormat BigDecimal amount,
            @RequestParam String currency,
            @RequestParam String entryType,
            @RequestParam(required = false) UUID referenceId,
            @RequestParam String description) {
        
        JournalEntry entry = ledgerUseCase.createDoubleEntry(
                debitAccountId, creditAccountId, amount, Currency.getInstance(currency),
                entryType, referenceId, "PAYMENT", description, "system");
        
        return ResponseEntity.ok(ApiResponse.success("Journal entry created", mapToResponse(entry)));
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountName(account.getAccountName())
                .accountType(account.getAccountType().name())
                .currency(account.getCurrency().getCurrencyCode())
                .balance(account.getBalance())
                .status(account.getStatus().name())
                .build();
    }

    private JournalEntryResponse mapToResponse(JournalEntry entry) {
        return JournalEntryResponse.builder()
                .id(entry.getId())
                .entryNumber(entry.getEntryNumber())
                .entryType(entry.getEntryType())
                .status(entry.getStatus().name())
                .description(entry.getDescription())
                .createdAt(entry.getCreatedAt())
                .build();
    }
}
