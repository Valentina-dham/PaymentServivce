package com.payment.payment_service.service;
import com.payment.payment_service.kafka.producer.PaymentEvent;
import com.payment.payment_service.kafka.producer.PaymentKafkaProducer;
import com.payment.payment_service.model.dto.CardRequest;
import com.payment.payment_service.model.entity.Card;
import com.payment.payment_service.model.entity.User;
import com.payment.payment_service.model.enums.CardStatus;
import com.payment.payment_service.model.enums.CardType;
import com.payment.payment_service.repository.CardRepository;
import com.payment.payment_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
@Service
public class CardService {
    @Autowired private CardRepository cardRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PaymentKafkaProducer kafkaProducer;
    public Card issueCard(CardRequest req) {
        User user = userRepository.findById(req.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        Card card = new Card();
        card.setUser(user); card.setCardHolderName(req.getCardHolderName());
        card.setCardType(req.getCardType()); card.setCardNumber(generateCardNumber(req.getCardType()));
        card.setCvv(generateCvv()); card.setCreditLimit(req.getCreditLimit());
        card.setAvailableBalance(req.getCreditLimit()); card.setStatus(CardStatus.INACTIVE);
        card.setExpiryDate(LocalDate.now().plusYears(4));
        return cardRepository.save(card);
    }
    public Card activateCard(Long id) {
        Card card = getCardById(id);
        if (card.getStatus() == CardStatus.BLOCKED) throw new RuntimeException("Blocked cards cannot be activated");
        card.setStatus(CardStatus.ACTIVE); card.setUpdatedAt(LocalDateTime.now());
        return cardRepository.save(card);
    }
    public Card blockCard(Long id, String reason) {
        Card card = getCardById(id);
        card.setStatus(CardStatus.BLOCKED); card.setUpdatedAt(LocalDateTime.now()); cardRepository.save(card);
        kafkaProducer.publishCardBlocked(PaymentEvent.builder().eventType("CARD_BLOCKED").transactionId(UUID.randomUUID().toString()).cardNumber(card.getCardNumber()).cardHolderName(card.getCardHolderName()).cardType(card.getCardType().name()).userEmail(card.getUser().getEmail()).userId(card.getUser().getId().toString()).timestamp(LocalDateTime.now()).responseMessage(reason).build());
        return card;
    }
    public Card updateLimit(Long id, BigDecimal newLimit) {
        Card card = getCardById(id);
        if (newLimit.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Limit must be > 0");
        card.setCreditLimit(newLimit); card.setAvailableBalance(newLimit.subtract(card.getCreditLimit().subtract(card.getAvailableBalance()))); card.setUpdatedAt(LocalDateTime.now());
        return cardRepository.save(card);
    }
    public Card getCardById(Long id) { return cardRepository.findById(id).orElseThrow(() -> new RuntimeException("Card not found: " + id)); }
    public List<Card> getCardsByUserId(Long userId) { return cardRepository.findByUserId(userId); }
    private String generateCardNumber(CardType type) {
        String prefix = type == CardType.AMEX ? "3782" : "5412";
        StringBuilder sb = new StringBuilder(prefix);
        Random rand = new Random();
        while (sb.length() < (type == CardType.AMEX ? 15 : 16)) sb.append(rand.nextInt(10));
        String num = sb.toString();
        return cardRepository.existsByCardNumber(num) ? generateCardNumber(type) : num;
    }
    private String generateCvv() { return String.format("%03d", new Random().nextInt(1000)); }
}