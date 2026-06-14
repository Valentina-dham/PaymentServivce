package com.payment.payment_service.exception;

import org.springframework.http.HttpStatus;

public class FraudDetectedException extends PaymentException {
    public FraudDetectedException(String reason) {
        super("Transaction blocked - fraud detected: " + reason,
              HttpStatus.FORBIDDEN, "FRAUD_DETECTED");
    }
}