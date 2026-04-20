package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.FareCalculatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class FareEventProducer {

    private static final Logger log = LoggerFactory.getLogger(FareEventProducer.class);
    private static final String TOPIC = "pricing.fare-calculated";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public FareEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendFareCalculated(FareCalculatedEvent event) {
        kafkaTemplate.send(TOPIC, event.getBookingId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish fare-calculated bookingId=[{}]: {}",
                                event.getBookingId(), ex.getMessage());
                    } else {
                        log.debug("Published pricing.fare-calculated bookingId=[{}]", event.getBookingId());
                    }
                });
    }
}
