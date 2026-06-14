package com.payment.payment_service.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.payment.payment_service.model.enums.TransactionStatus;
import com.payment.payment_service.model.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String transactionId;
    @Column(nullable = false) private BigDecimal amount;
    @Column(nullable = false) private String currency = "USD";
    @Column(nullable = false) private String merchantName;
    private String merchantCategory;
    private String merchantCountry;
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransactionType transactionType;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransactionStatus status = TransactionStatus.PENDING;
    private String responseCode;
    private String responseMessage;
    private String networkTransactionId;
    @Column(updatable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime processedAt;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "transactions"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @JsonIgnore
    @OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL)
    private FraudAlert fraudAlert;
}