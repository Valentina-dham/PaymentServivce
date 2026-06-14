package com.payment.payment_service.repository;

import com.payment.payment_service.model.entity.Card;
import com.payment.payment_service.model.enums.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByCardNumber(String cardNumber);
    List<Card> findByUserId(Long userId);
    List<Card> findByStatus(CardStatus status);
    boolean existsByCardNumber(String cardNumber);
}