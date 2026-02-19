package com.payment.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when an idempotency key violation occurs.
 */
public class IdempotencyKeyException extends BaseException {

    public IdempotencyKeyException(String idempotencyKey) {
        super("IDEMPOTENCY_KEY_EXISTS", HttpStatus.CONFLICT,
              String.format("Request with idempotency key %s has already been processed", idempotencyKey));
    }
}
