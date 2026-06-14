package com.payment.payment_service.repository;

import com.payment.payment_service.model.entity.Refund;
import com.payment.payment_service.model.enums.RefundStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {
    Optional<Refund> findByRefundId(String refundId);
    List<Refund> findByTransactionId(Long transactionId);
    List<Refund> findByStatus(RefundStatus status);
}