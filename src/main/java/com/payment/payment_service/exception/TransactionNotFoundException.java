package com.payment.payment_service.exception;

import org.springframework.http.HttpStatus;

public class TransactionNotFoundException extends PaymentException {
    public TransactionNotFoundException(String transactionId) {
        super("Transaction not found: " + transactionId,
              HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND");
    }
}