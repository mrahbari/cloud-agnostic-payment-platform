package com.payment.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when optimistic locking fails due to concurrent modifications.
 */
public class OptimisticLockingException extends BaseException {

    public OptimisticLockingException(String entityType, String entityId) {
        super("OPTIMISTIC_LOCK_FAILURE", HttpStatus.CONFLICT,
              String.format("Concurrent modification detected for %s with id %s", entityType, entityId));
    }

    public OptimisticLockingException(String message) {
        super("OPTIMISTIC_LOCK_FAILURE", HttpStatus.CONFLICT, message);
    }
}
