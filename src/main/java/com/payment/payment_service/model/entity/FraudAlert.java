package com.payment.payment_service.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.payment.payment_service.model.enums.FraudSeverity;
import com.payment.payment_service.model.enums.FraudStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String alertCode;
    @Column(nullable = false) private String reason;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private FraudSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private FraudStatus status = FraudStatus.OPEN;
    private String resolvedBy;
    private String resolutionNote;
    @Column(updatable = false) private LocalDateTime detectedAt = LocalDateTime.now();
    private LocalDateTime resolvedAt;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "fraudAlert"})
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;
}