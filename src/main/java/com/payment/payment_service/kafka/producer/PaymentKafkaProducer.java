package com.payment.payment_service.kafka.producer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
@Slf4j
@Service
public class PaymentKafkaProducer {
    @Autowired private KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    public void publishPaymentInitiated(PaymentEvent e)  { publish("payment.initiated",  e.getTransactionId(), e); }
    public void publishPaymentCompleted(PaymentEvent e)  { publish("payment.completed",  e.getTransactionId(), e); publish("notification.send", e.getTransactionId(), e); }
    public void publishPaymentFailed(PaymentEvent e)     { publish("payment.failed",     e.getTransactionId(), e); publish("notification.send", e.getTransactionId(), e); }
    public void publishFraudDetected(PaymentEvent e)     { publish("fraud.detected",     e.getTransactionId(), e); publish("notification.send", e.getTransactionId(), e); }
    public void publishCardBlocked(PaymentEvent e)       { publish("card.blocked",       e.getTransactionId(), e); publish("notification.send", e.getTransactionId(), e); }
    public void publishRefundInitiated(PaymentEvent e)   { publish("refund.initiated",   e.getTransactionId(), e); publish("notification.send", e.getTransactionId(), e); }
    private void publish(String topic, String key, PaymentEvent event) {
        kafkaTemplate.send(topic, key, event).whenComplete((r, ex) -> {
            if (ex == null) log.info("Published to [{}] offset [{}]", topic, r.getRecordMetadata().offset());
            else log.error("Failed to publish to [{}]: {}", topic, ex.getMessage());
        });
    }
}