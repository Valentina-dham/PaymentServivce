package com.payment.payment_service.model.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class PaymentRequest {
    @NotBlank private String cardNumber;
    @NotBlank private String cvv;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    private String currency = "USD";
    @NotBlank private String merchantName;
    private String merchantCategory;
    private String merchantCountry;
    private String description;
}