package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.PaymentResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);

    public static final String TOPIC_DEBIT_RESULT = "payment.debit-result";
    public static final String TOPIC_CREDIT_RESULT = "payment.credit-result";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishDebitResult(PaymentResultEvent event) {
        send(TOPIC_DEBIT_RESULT, event.getBookingId().toString(), event);
    }

    public void publishCreditResult(PaymentResultEvent event) {
        send(TOPIC_CREDIT_RESULT, event.getBookingId().toString(), event);
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload).whenComplete((r, ex) -> {
            if (ex != null) log.error("Failed to publish to {} key={}: {}", topic, key, ex.getMessage());
            else log.debug("Published to {} key={}", topic, key);
        });
    }
}
