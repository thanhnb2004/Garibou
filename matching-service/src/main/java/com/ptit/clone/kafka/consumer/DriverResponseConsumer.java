package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.DriverResponseEvent;
import com.ptit.clone.service.MatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DriverResponseConsumer {

    private static final Logger log = LoggerFactory.getLogger(DriverResponseConsumer.class);

    private final MatchingService matchingService;

    public DriverResponseConsumer(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @KafkaListener(topics = "driver.response", groupId = "${spring.kafka.consumer.group-id}")
    public void onDriverResponse(DriverResponseEvent event) {
        log.info("Received driver.response bookingId=[{}] driverId=[{}] decision=[{}]",
                event.getBookingId(), event.getDriverId(), event.getDecision());
        matchingService.onDriverResponse(event);
    }
}
