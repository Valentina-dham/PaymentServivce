package com.payment.payment_service.exception;

import org.springframework.http.HttpStatus;

public class CardNotFoundException extends PaymentException {
    public CardNotFoundException(String cardNumber) {
        super("Card not found: " + cardNumber, HttpStatus.NOT_FOUND, "CARD_NOT_FOUND");
    }
}