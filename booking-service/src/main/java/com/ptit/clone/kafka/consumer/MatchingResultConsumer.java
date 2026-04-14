package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.MatchingResultEvent;
import com.ptit.clone.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MatchingResultConsumer {

    private static final Logger log = LoggerFactory.getLogger(MatchingResultConsumer.class);

    private final BookingService bookingService;

    public MatchingResultConsumer(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @KafkaListener(topics = "matching.driver-found", groupId = "${spring.kafka.consumer.group-id}")
    public void onMatchingResult(MatchingResultEvent event) {
        log.info("Received matching result for booking [{}] matched={}", event.getBookingId(), event.isMatched());
        if (event.isMatched()) {
            bookingService.applyMatchFound(event.getBookingId(), event.getDriverId());
        } else {
            bookingService.cancelBooking(event.getBookingId(), event.getFailReason());
        }
    }
}
