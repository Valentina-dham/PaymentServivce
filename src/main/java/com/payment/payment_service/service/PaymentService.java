package com.payment.payment_service.service;

import com.payment.payment_service.exception.*;
import com.payment.payment_service.kafka.producer.PaymentEvent;
import com.payment.payment_service.kafka.producer.PaymentKafkaProducer;
import com.payment.payment_service.model.dto.PaymentRequest;
import com.payment.payment_service.model.dto.RefundRequest;
import com.payment.payment_service.model.entity.*;
import com.payment.payment_service.model.enums.*;
import com.payment.payment_service.repository.*;
import com.payment.payment_service.simulator.CardNetworkResponse;
import com.payment.payment_service.simulator.PaymentNetworkSimulator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PaymentService {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private CardRepository cardRepository;
    @Autowired private RefundRepository refundRepository;
    @Autowired private PaymentNetworkSimulator networkSimulator;
    @Autowired private FraudDetectionService fraudDetectionService;
    @Autowired private PaymentKafkaProducer kafkaProducer;

    // No @Transactional here — each repository.save() commits individually
    // This allows REQUIRES_NEW fraud alert to see committed transaction row
    public Transaction initiatePayment(PaymentRequest request) {

        // 1. Card lookup
        Card card = cardRepository.findByCardNumber(request.getCardNumber())
                .orElseThrow(() -> new CardNotFoundException(request.getCardNumber()));

        // 2. CVV validation
        if (!card.getCvv().equals(request.getCvv()))
            throw new InvalidCardException("CVV does not match");

        // 3. Card status checks
        if (card.getStatus() == CardStatus.BLOCKED)
            throw new InvalidCardException("Card is blocked");
        if (card.getStatus() == CardStatus.EXPIRED)
            throw new InvalidCardException("Card is expired");

        // 4. Funds check
        if (card.getAvailableBalance().compareTo(request.getAmount()) < 0)
            throw new InsufficientFundsException(request.getAmount(), card.getAvailableBalance());

        // 5. Save PENDING transaction — commits immediately (no outer transaction)
        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        txn.setCard(card);
        txn.setAmount(request.getAmount());
        txn.setCurrency(request.getCurrency());
        txn.setMerchantName(request.getMerchantName());
        txn.setMerchantCategory(request.getMerchantCategory());
        txn.setMerchantCountry(request.getMerchantCountry());
        txn.setDescription(request.getDescription());
        txn.setTransactionType(TransactionType.PURCHASE);
        txn.setStatus(TransactionStatus.PENDING);
        txn = transactionRepository.save(txn); // ← committed to DB here

        // 6. Fraud check — txn is now committed, REQUIRES_NEW can reference it
        FraudDetectionService.FraudCheckResult fraud = fraudDetectionService.checkFraud(
                card, request.getAmount(), request.getMerchantCategory(), request.getMerchantCountry());

        if (fraud.isFraud()) {
            txn.setStatus(TransactionStatus.DECLINED);
            transactionRepository.save(txn);
            fraudDetectionService.createFraudAlert(txn, fraud.reasons(), fraud.severity());
            log.warn("Fraud detected for card {}: {}", card.getCardNumber(), fraud.reasons());
            throw new FraudDetectedException(String.join("; ", fraud.reasons()));
        }

        // 7. Network simulation
        CardNetworkResponse networkResponse = networkSimulator.processPayment(
                card, request.getAmount(), request.getMerchantName(), request.getMerchantCategory());

        txn.setResponseCode(networkResponse.getResponseCode());
        txn.setResponseMessage(networkResponse.getResponseMessage());
        txn.setNetworkTransactionId(networkResponse.getNetworkTransactionId());

        if (networkResponse.isApproved()) {
            txn.setStatus(TransactionStatus.APPROVED);
            txn.setProcessedAt(LocalDateTime.now());
            card.setAvailableBalance(card.getAvailableBalance().subtract(request.getAmount()));
            cardRepository.save(card);
            log.info("Payment APPROVED: {} for ${}", txn.getTransactionId(), txn.getAmount());
        } else {
            txn.setStatus(TransactionStatus.DECLINED);
            log.warn("Payment DECLINED: {} - {}", txn.getTransactionId(), networkResponse.getResponseMessage());
        }

        txn = transactionRepository.save(txn);

        // 8. Kafka event (non-blocking)
        try {
            String userEmail = card.getUser() != null ? card.getUser().getEmail() : "";
            String userId    = card.getUser() != null ? card.getUser().getId().toString() : "";
            kafkaProducer.publishPaymentInitiated(PaymentEvent.builder()
                    .eventType(txn.getStatus() == TransactionStatus.APPROVED
                            ? "PAYMENT_COMPLETED" : "PAYMENT_FAILED")
                    .transactionId(txn.getTransactionId())
                    .cardNumber(card.getCardNumber())
                    .cardHolderName(card.getCardHolderName())
                    .cardType(card.getCardType() != null ? card.getCardType().name() : "")
                    .userEmail(userEmail)
                    .userId(userId)
                    .amount(txn.getAmount())
                    .currency(txn.getCurrency())
                    .merchantName(txn.getMerchantName())
                    .status(txn.getStatus().name())
                    .responseMessage(networkResponse.getResponseMessage())
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            log.warn("Kafka publish failed (non-critical): {}", e.getMessage());
        }

        return txn;
    }

    @Transactional
    public Refund initiateRefund(RefundRequest request) {

        Transaction txn = transactionRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new TransactionNotFoundException(request.getTransactionId()));

        if (txn.getStatus() != TransactionStatus.APPROVED)
            throw new PaymentException(
                    "Only APPROVED transactions can be refunded. Current status: " + txn.getStatus(),
                    HttpStatus.UNPROCESSABLE_ENTITY, "REFUND_NOT_ELIGIBLE");

        BigDecimal refundAmount = request.getAmount() != null
                ? request.getAmount() : txn.getAmount();

        if (refundAmount.compareTo(txn.getAmount()) > 0)
            throw new PaymentException(
                    "Refund amount " + refundAmount + " exceeds original amount " + txn.getAmount(),
                    HttpStatus.UNPROCESSABLE_ENTITY, "REFUND_EXCEEDS_ORIGINAL");

        Refund refund = new Refund();
        refund.setRefundId("RFD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        refund.setTransaction(txn);
        refund.setAmount(refundAmount);
        refund.setReason(request.getReason());
        refund.setStatus(RefundStatus.COMPLETED);
        refund.setProcessedAt(LocalDateTime.now());
        refund = refundRepository.save(refund);

        Card card = txn.getCard();
        card.setAvailableBalance(card.getAvailableBalance().add(refundAmount));
        cardRepository.save(card);

        txn.setStatus(TransactionStatus.REFUNDED);
        transactionRepository.save(txn);

        log.info("Refund COMPLETED: {} for ${}", refund.getRefundId(), refundAmount);
        return refund;
    }

    public Transaction getTransaction(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
    }

    public List<Transaction> getTransactionHistory(Long cardId) {
        cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("ID: " + cardId));
        return transactionRepository.findByCardIdOrderByCreatedAtDesc(cardId);
    }
}