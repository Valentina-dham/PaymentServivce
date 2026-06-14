package com.payment.payment_service.service;

import com.payment.payment_service.model.entity.Card;
import com.payment.payment_service.model.entity.FraudAlert;
import com.payment.payment_service.model.entity.Transaction;
import com.payment.payment_service.model.enums.FraudSeverity;
import com.payment.payment_service.model.enums.FraudStatus;
import com.payment.payment_service.repository.FraudAlertRepository;
import com.payment.payment_service.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FraudDetectionService {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private FraudAlertRepository fraudAlertRepository;

    public FraudCheckResult checkFraud(Card card, BigDecimal amount,
                                       String merchantCategory, String merchantCountry) {
        List<String> flags = new ArrayList<>();
        FraudSeverity severity = FraudSeverity.LOW;

        // Rule 1: Amount exceeds 80% of credit limit
        if (amount.compareTo(card.getCreditLimit().multiply(new BigDecimal("0.80"))) > 0) {
            flags.add("Amount exceeds 80% of credit limit");
            severity = FraudSeverity.HIGH;
        }

        // Rule 2: High velocity — 3+ transactions in last 1 minute
        if (transactionRepository.findRecentByCardId(
                card.getId(), LocalDateTime.now().minusMinutes(1)).size() >= 3) {
            flags.add("High velocity transactions");
            severity = FraudSeverity.CRITICAL;
        }

        // Rule 3: High-risk merchant category
        if (merchantCategory != null &&
            (merchantCategory.toUpperCase().contains("CASINO") ||
             merchantCategory.toUpperCase().contains("CRYPTO"))) {
            flags.add("High-risk merchant");
            if (severity.ordinal() < FraudSeverity.MEDIUM.ordinal())
                severity = FraudSeverity.MEDIUM;
        }

        return new FraudCheckResult(!flags.isEmpty(), flags, severity);
    }

    // REQUIRES_NEW = saves in its own transaction, survives outer rollback
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FraudAlert createFraudAlert(Transaction transaction,
                                       List<String> reasons, FraudSeverity severity) {
        FraudAlert alert = new FraudAlert();
        alert.setAlertCode("FRAUD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        alert.setReason(String.join("; ", reasons));
        alert.setSeverity(severity);
        alert.setStatus(FraudStatus.OPEN);
        alert.setTransaction(transaction);
        FraudAlert saved = fraudAlertRepository.save(alert);
        log.info("[FRAUD] Alert created: {} | {} | {}",
                saved.getAlertCode(), severity, saved.getReason());
        return saved;
    }

    public List<FraudAlert> getOpenAlerts() {
        return fraudAlertRepository.findByStatus(FraudStatus.OPEN);
    }

    public FraudAlert resolveAlert(Long id, String by, String note) {
        FraudAlert a = fraudAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + id));
        a.setStatus(FraudStatus.RESOLVED);
        a.setResolvedBy(by);
        a.setResolutionNote(note);
        a.setResolvedAt(LocalDateTime.now());
        return fraudAlertRepository.save(a);
    }

    public record FraudCheckResult(boolean isFraud, List<String> reasons, FraudSeverity severity) {}
}