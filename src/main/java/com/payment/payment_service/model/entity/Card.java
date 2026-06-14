package com.payment.payment_service.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.payment.payment_service.model.enums.CardStatus;
import com.payment.payment_service.model.enums.CardType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String cardNumber;
    @Column(nullable = false) private String cardHolderName;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private CardType cardType;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private CardStatus status = CardStatus.INACTIVE;
    @Column(nullable = false) private BigDecimal creditLimit;
    @Column(nullable = false) private BigDecimal availableBalance;
    @Column(nullable = false) private String cvv;
    @Column(nullable = false) private LocalDate expiryDate;
    @Column(updatable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "cards"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JsonIgnore
    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL)
    private List<Transaction> transactions;
}