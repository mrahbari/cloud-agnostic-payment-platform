package com.payment.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.Instant;

/**
 * Base exception for all payment platform exceptions.
 * Provides consistent error handling across all microservices.
 */
@Getter
public abstract class BaseException extends RuntimeException {
    
    private final String errorCode;
    private final HttpStatus httpStatus;
    private final Instant timestamp;
    private final String path;

    protected BaseException(String errorCode, HttpStatus httpStatus, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.timestamp = Instant.now();
        this.path = null;
    }

    protected BaseException(String errorCode, HttpStatus httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.timestamp = Instant.now();
        this.path = null;
    }

    public BaseException withPath(String path) {
        return new PaymentException(this.errorCode, this.httpStatus, this.getMessage(), path, this.getCause());
    }
}
