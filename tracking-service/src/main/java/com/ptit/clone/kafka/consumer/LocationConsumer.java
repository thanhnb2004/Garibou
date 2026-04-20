package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.DriverLocationEvent;
import com.ptit.clone.service.TrackingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LocationConsumer {

    private final TrackingService trackingService;

    public LocationConsumer(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @KafkaListener(topics = "driver.location", groupId = "tracking-service")
    public void onLocation(DriverLocationEvent event) {
        trackingService.updateLocation(event.getDriverId(), event.getLat(), event.getLng());
    }
}
