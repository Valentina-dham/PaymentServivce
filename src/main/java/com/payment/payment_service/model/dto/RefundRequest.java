package com.payment.payment_service.model.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class RefundRequest {
    @NotBlank private String transactionId;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotBlank private String reason;
}