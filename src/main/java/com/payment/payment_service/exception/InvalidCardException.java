package com.payment.payment_service.exception;

import org.springframework.http.HttpStatus;

public class InvalidCardException extends PaymentException {
    public InvalidCardException(String reason) {
        super("Invalid card: " + reason, HttpStatus.BAD_REQUEST, "INVALID_CARD");
    }
}