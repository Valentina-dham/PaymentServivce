package com.payment.payment_service.exception;

import org.springframework.http.HttpStatus;
import java.math.BigDecimal;

public class InsufficientFundsException extends PaymentException {
    public InsufficientFundsException(BigDecimal requested, BigDecimal available) {
        super("Insufficient funds. Requested: " + requested + ", Available: " + available,
              HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_FUNDS");
    }
}