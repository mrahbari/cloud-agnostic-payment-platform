package com.payment.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when fraud is detected.
 */
public class FraudDetectedException extends BaseException {

    public FraudDetectedException(String transactionId, String reason) {
        super("FRAUD_DETECTED", HttpStatus.FORBIDDEN,
              String.format("Transaction %s blocked due to fraud detection: %s", transactionId, reason));
    }

    public FraudDetectedException(String message) {
        super("FRAUD_DETECTED", HttpStatus.FORBIDDEN, message);
    }
}
