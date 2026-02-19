package com.payment.wallet.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for Wallet domain entity.
 */
class WalletTest {

    private Wallet wallet;
    private Currency usd;

    @BeforeEach
    void setUp() {
        usd = Currency.getInstance("USD");
        wallet = Wallet.builder()
                .userId(UUID.randomUUID())
                .currency(usd)
                .build();
    }

    @Test
    @DisplayName("Should create wallet with zero balance")
    void testWalletCreation() {
        assertThat(wallet.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(wallet.getPendingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.ACTIVE);
        assertThat(wallet.getCurrency()).isEqualTo(usd);
    }

    @Test
    @DisplayName("Should credit funds to wallet")
    void testCredit() {
        BigDecimal amount = new BigDecimal("100.00");
        
        wallet.credit(amount);

        assertThat(wallet.getBalance()).isEqualByComparingTo("100.00");
        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("100.00");
        assertThat(wallet.getPendingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should debit funds from wallet")
    void testDebit() {
        wallet.credit(new BigDecimal("100.00"));
        BigDecimal amount = new BigDecimal("50.00");

        wallet.debit(amount);

        assertThat(wallet.getBalance()).isEqualByComparingTo("50.00");
        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("Should throw exception when debiting more than available balance")
    void testDebitInsufficientFunds() {
        wallet.credit(new BigDecimal("50.00"));
        BigDecimal amount = new BigDecimal("100.00");

        assertThatThrownBy(() -> wallet.debit(amount))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient available balance");
    }

    @Test
    @DisplayName("Should hold funds from available balance")
    void testHold() {
        wallet.credit(new BigDecimal("100.00"));
        BigDecimal amount = new BigDecimal("30.00");

        wallet.hold(amount);

        assertThat(wallet.getBalance()).isEqualByComparingTo("100.00");
        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("70.00");
        assertThat(wallet.getPendingBalance()).isEqualByComparingTo("30.00");
    }

    @Test
    @DisplayName("Should release held funds back to available")
    void testReleaseHold() {
        wallet.credit(new BigDecimal("100.00"));
        wallet.hold(new BigDecimal("30.00"));

        wallet.releaseHold(new BigDecimal("30.00"));

        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("100.00");
        assertThat(wallet.getPendingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should complete hold by deducting from pending")
    void testCompleteHold() {
        wallet.credit(new BigDecimal("100.00"));
        wallet.hold(new BigDecimal("50.00"));

        wallet.completeHold(new BigDecimal("50.00"));

        assertThat(wallet.getBalance()).isEqualByComparingTo("100.00");
        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("50.00");
        assertThat(wallet.getPendingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should throw exception when holding more than available")
    void testHoldInsufficientFunds() {
        wallet.credit(new BigDecimal("50.00"));

        assertThatThrownBy(() -> wallet.hold(new BigDecimal("100.00")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient available balance");
    }

    @Test
    @DisplayName("Should throw exception for negative credit amount")
    void testCreditNegativeAmount() {
        assertThatThrownBy(() -> wallet.credit(new BigDecimal("-10.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Amount must be positive");
    }

    @Test
    @DisplayName("Should throw exception for null amount")
    void testCreditNullAmount() {
        assertThatThrownBy(() -> wallet.credit(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Amount must be positive");
    }

    @Test
    @DisplayName("Should check sufficient funds correctly")
    void testHasSufficientFunds() {
        wallet.credit(new BigDecimal("100.00"));

        assertThat(wallet.hasSufficientFunds(new BigDecimal("50.00"))).isTrue();
        assertThat(wallet.hasSufficientFunds(new BigDecimal("100.00"))).isTrue();
        assertThat(wallet.hasSufficientFunds(new BigDecimal("150.00"))).isFalse();
    }

    @Test
    @DisplayName("Should freeze wallet")
    void testFreeze() {
        wallet.freeze("Suspicious activity");

        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.FROZEN);
    }

    @Test
    @DisplayName("Should activate wallet")
    void testActivate() {
        wallet.freeze("Test");
        wallet.activate();

        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should not close wallet with positive balance")
    void testCloseWithBalance() {
        wallet.credit(new BigDecimal("10.00"));

        assertThatThrownBy(() -> wallet.close())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot close wallet with non-zero balance");
    }

    @Test
    @DisplayName("Should close wallet with zero balance")
    void testCloseWithZeroBalance() {
        wallet.close();

        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.CLOSED);
    }
}
