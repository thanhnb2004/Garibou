package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.MatchingResultEvent;
import com.ptit.clone.service.TrackingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingMatchedConsumer {

    private final TrackingService trackingService;

    public BookingMatchedConsumer(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @KafkaListener(topics = "booking.matched", groupId = "tracking-service")
    public void onMatched(MatchingResultEvent event) {
        if (event.isMatched() && event.getDriverId() != null) {
            trackingService.bindBookingDriver(event.getBookingId(), event.getDriverId());
        }
    }
}
