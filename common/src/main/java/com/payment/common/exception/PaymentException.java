package com.payment.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a payment-related operation fails.
 */
@Getter
public class PaymentException extends BaseException {
    
    private final String path;

    public PaymentException(String errorCode, String message) {
        super(errorCode, HttpStatus.BAD_REQUEST, message);
        this.path = null;
    }

    public PaymentException(String errorCode, HttpStatus httpStatus, String message) {
        super(errorCode, httpStatus, message);
        this.path = null;
    }

    public PaymentException(String errorCode, HttpStatus httpStatus, String message, String path) {
        super(errorCode, httpStatus, message);
        this.path = path;
    }

    public PaymentException(String errorCode, HttpStatus httpStatus, String message, String path, Throwable cause) {
        super(errorCode, httpStatus, message, cause);
        this.path = path;
    }

    public PaymentException(String errorCode, String message, Throwable cause) {
        super(errorCode, HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
        this.path = null;
    }
}
