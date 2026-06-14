package com.payment.payment_service.simulator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CardNetworkResponse {
    private String responseCode;
    private String responseMessage;
    private String networkTransactionId;
    private boolean approved;
    private BigDecimal approvedAmount;
    private String authorizationCode;
    private String networkName;
    private LocalDateTime processedAt;
}