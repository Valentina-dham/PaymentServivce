package com.payment.payment_service.repository;

import com.payment.payment_service.model.entity.FraudAlert;
import com.payment.payment_service.model.enums.FraudStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {
    List<FraudAlert> findByStatus(FraudStatus status);
    List<FraudAlert> findByTransactionCardUserId(Long userId);
}