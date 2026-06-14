package com.payment.payment_service.kafka.consumer;
import com.payment.payment_service.kafka.producer.PaymentEvent;
import com.payment.payment_service.model.entity.Notification;
import com.payment.payment_service.model.entity.User;
import com.payment.payment_service.model.enums.NotificationType;
import com.payment.payment_service.repository.NotificationRepository;
import com.payment.payment_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Slf4j
@Service
public class NotificationKafkaConsumer {
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private UserRepository userRepository;
    @KafkaListener(topics = "notification.send", groupId = "payment-group")
    public void handleNotification(PaymentEvent event) {
        log.info("Notification received: {} txn: {}", event.getEventType(), event.getTransactionId());
        try {
            User user = userRepository.findByEmail(event.getUserEmail()).orElse(null);
            Notification n = new Notification();
            n.setUser(user); n.setSentTo(event.getUserEmail()); n.setSent(true); n.setSentAt(LocalDateTime.now());
            switch (event.getEventType()) {
                case "PAYMENT_COMPLETED" -> { n.setType(NotificationType.PAYMENT_SUCCESS); n.setTitle("Payment Successful"); n.setMessage("Payment of " + event.getCurrency() + " " + event.getAmount() + " at " + event.getMerchantName() + " approved. TXN: " + event.getTransactionId()); }
                case "PAYMENT_FAILED"    -> { n.setType(NotificationType.PAYMENT_FAILED);  n.setTitle("Payment Failed");     n.setMessage("Payment of " + event.getCurrency() + " " + event.getAmount() + " declined. Reason: " + event.getResponseMessage()); }
                case "FRAUD_DETECTED"   -> { n.setType(NotificationType.FRAUD_ALERT);      n.setTitle("Fraud Alert!");       n.setMessage("Suspicious activity on card ending " + event.getCardNumber().substring(event.getCardNumber().length()-4) + ". TXN: " + event.getTransactionId()); }
                case "CARD_BLOCKED"     -> { n.setType(NotificationType.CARD_BLOCKED);     n.setTitle("Card Blocked");       n.setMessage("Your " + event.getCardType() + " card has been blocked."); }
                case "REFUND_INITIATED" -> { n.setType(NotificationType.REFUND_PROCESSED); n.setTitle("Refund Initiated");   n.setMessage("Refund of " + event.getAmount() + " initiated for TXN: " + event.getTransactionId()); }
                default                 -> { n.setType(NotificationType.PAYMENT_SUCCESS);  n.setTitle("Notification");       n.setMessage("Transaction " + event.getTransactionId() + " processed."); }
            }
            notificationRepository.save(n);
        } catch (Exception e) { log.error("Notification error: {}", e.getMessage()); }
    }
}