package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.BookingRequestedEvent;
import com.ptit.clone.service.MatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingRequestedConsumer.class);

    private final MatchingService matchingService;

    public BookingRequestedConsumer(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @KafkaListener(topics = "booking.requested", groupId = "${spring.kafka.consumer.group-id}")
    public void onBookingRequested(BookingRequestedEvent event) {
        log.info("Received booking.requested for bookingId=[{}]", event.getBookingId());
        matchingService.startMatching(event);
    }
}
