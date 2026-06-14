package com.payment.payment_service.simulator;
import com.payment.payment_service.model.entity.Card;
import com.payment.payment_service.model.enums.CardStatus;
import com.payment.payment_service.model.enums.CardType;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;
@Service
public class PaymentNetworkSimulator {
    private final Random random = new Random();
    public CardNetworkResponse processPayment(Card card, BigDecimal amount, String merchantName, String merchantCategory) {
        String network = card.getCardType() == CardType.AMEX ? "AMEX" : "MASTERCARD";
        if (card.getStatus() != CardStatus.ACTIVE) return buildResponse("62", "Card blocked or inactive", false, BigDecimal.ZERO, network);
        if (card.getExpiryDate().isBefore(LocalDate.now())) return buildResponse("54", "Card expired", false, BigDecimal.ZERO, network);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return buildResponse("13", "Invalid amount", false, BigDecimal.ZERO, network);
        if (amount.compareTo(card.getAvailableBalance()) > 0) return buildResponse("51", "Insufficient funds", false, BigDecimal.ZERO, network);
        if (amount.compareTo(card.getCreditLimit().multiply(new BigDecimal("0.90"))) > 0) return buildResponse("61", "Exceeds transaction limit", false, BigDecimal.ZERO, network);
        if (merchantCategory != null && isHighRisk(merchantCategory) && random.nextInt(100) < 20) return buildResponse("59", "Suspected fraud", false, BigDecimal.ZERO, network);
        if (random.nextInt(100) < 1) return buildResponse("96", "Network timeout", false, BigDecimal.ZERO, network);
        return buildResponse("00", "Approved", true, amount, network);
    }
    public CardNetworkResponse processRefund(Card card, BigDecimal amount) {
        String network = card.getCardType() == CardType.AMEX ? "AMEX" : "MASTERCARD";
        if (random.nextInt(100) < 2) return buildResponse("96", "Refund network error", false, BigDecimal.ZERO, network);
        return buildResponse("00", "Refund approved", true, amount, network);
    }
    private boolean isHighRisk(String cat) { String c = cat.toUpperCase(); return c.contains("CASINO") || c.contains("GAMBLING") || c.contains("CRYPTO") || c.contains("ADULT"); }
    private CardNetworkResponse buildResponse(String code, String message, boolean approved, BigDecimal amount, String network) {
        return CardNetworkResponse.builder().responseCode(code).responseMessage(message).approved(approved).approvedAmount(approved ? amount : BigDecimal.ZERO).networkTransactionId(approved ? "NTX-" + UUID.randomUUID().toString().substring(0,12).toUpperCase() : null).authorizationCode(approved ? String.format("%06d", new Random().nextInt(999999)) : null).networkName(network).processedAt(LocalDateTime.now()).build();
    }
}