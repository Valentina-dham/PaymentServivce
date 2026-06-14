package com.payment.payment_service.repository;

import com.payment.payment_service.model.entity.Transaction;
import com.payment.payment_service.model.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByCardId(Long cardId);
    List<Transaction> findByCardIdOrderByCreatedAtDesc(Long cardId);
    List<Transaction> findByStatus(TransactionStatus status);

    @Query("SELECT t FROM Transaction t WHERE t.card.id = :cardId AND t.createdAt >= :since")
    List<Transaction> findRecentByCardId(Long cardId, LocalDateTime since);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.card.id = :cardId AND t.createdAt >= :since AND t.status = 'APPROVED'")
    BigDecimal sumApprovedAmountSince(Long cardId, LocalDateTime since);
}