package com.payment.payment_service.kafka.producer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {
    private String eventType;
    private String transactionId;
    private String cardNumber;
    private String cardHolderName;
    private String cardType;
    private String userEmail;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String merchantName;
    private String status;
    private String reason;
    private String responseMessage;
    private LocalDateTime timestamp;
}