package com.payment.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a duplicate transaction is detected.
 */
public class DuplicateTransactionException extends BaseException {

    public DuplicateTransactionException(String idempotencyKey) {
        super("DUPLICATE_TRANSACTION", HttpStatus.CONFLICT,
              String.format("Transaction with idempotency key %s already exists", idempotencyKey));
    }
}
