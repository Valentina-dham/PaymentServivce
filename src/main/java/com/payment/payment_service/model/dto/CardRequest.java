package com.payment.payment_service.model.dto;
import com.payment.payment_service.model.enums.CardType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class CardRequest {
    @NotNull private Long userId;
    @NotBlank private String cardHolderName;
    @NotNull private CardType cardType;
    @NotNull @DecimalMin("100.00") private BigDecimal creditLimit;
}