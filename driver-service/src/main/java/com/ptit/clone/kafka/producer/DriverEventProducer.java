package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.DriverLocationEvent;
import com.ptit.clone.dto.kafka.DriverRegisteredEvent;
import com.ptit.clone.dto.kafka.DriverResponseEvent;
import com.ptit.clone.dto.kafka.DriverStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DriverEventProducer {

    private static final Logger log = LoggerFactory.getLogger(DriverEventProducer.class);

    public static final String TOPIC_DRIVER_REGISTERED = "driver.registered";
    public static final String TOPIC_DRIVER_LOCATION = "driver.location";
    public static final String TOPIC_DRIVER_STATUS = "driver.status";
    public static final String TOPIC_DRIVER_RESPONSE = "driver.response";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DriverEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishDriverRegistered(DriverRegisteredEvent event) {
        send(TOPIC_DRIVER_REGISTERED, event.getDriverId().toString(), event);
    }

    public void publishDriverLocation(DriverLocationEvent event) {
        send(TOPIC_DRIVER_LOCATION, event.getDriverId().toString(), event);
    }

    public void publishDriverStatus(DriverStatusEvent event) {
        send(TOPIC_DRIVER_STATUS, event.getDriverId().toString(), event);
    }

    public void publishDriverResponse(DriverResponseEvent event) {
        send(TOPIC_DRIVER_RESPONSE, event.getDriverId().toString(), event);
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload).whenComplete((r, ex) -> {
            if (ex != null) log.error("Failed to publish to {} key={}: {}", topic, key, ex.getMessage());
            else log.debug("Published to {} key={}", topic, key);
        });
    }
}
