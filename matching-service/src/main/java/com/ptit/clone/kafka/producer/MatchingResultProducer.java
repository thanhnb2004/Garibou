package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.DriverRideRequestEvent;
import com.ptit.clone.dto.kafka.MatchingResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MatchingResultProducer {

    private static final Logger log = LoggerFactory.getLogger(MatchingResultProducer.class);

    public static final String TOPIC_MATCHING_RESULT  = "matching.driver-found";
    public static final String TOPIC_DRIVER_REQUEST   = "driver.ride-request";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MatchingResultProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMatchingResult(MatchingResultEvent event) {
        send(TOPIC_MATCHING_RESULT, event.getBookingId().toString(), event);
    }

    public void sendRideRequestToDriver(DriverRideRequestEvent event) {
        send(TOPIC_DRIVER_REQUEST, event.getDriverId().toString(), event);
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish to [{}] key [{}]: {}", topic, key, ex.getMessage());
                    } else {
                        log.debug("Published to [{}] key [{}]", topic, key);
                    }
                });
    }
}
