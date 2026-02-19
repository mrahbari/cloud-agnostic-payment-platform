package com.payment.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a user has insufficient funds for an operation.
 */
public class InsufficientFundsException extends BaseException {

    public InsufficientFundsException(String walletId, String requestedAmount, String availableBalance) {
        super("INSUFFICIENT_FUNDS", HttpStatus.PAYMENT_REQUIRED,
              String.format("Wallet %s has insufficient funds. Requested: %s, Available: %s", 
                          walletId, requestedAmount, availableBalance));
    }

    public InsufficientFundsException(String message) {
        super("INSUFFICIENT_FUNDS", HttpStatus.PAYMENT_REQUIRED, message);
    }
}
