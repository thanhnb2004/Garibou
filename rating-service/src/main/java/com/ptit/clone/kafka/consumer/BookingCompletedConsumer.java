package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.BookingCompletedEvent;
import com.ptit.clone.service.RatingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingCompletedConsumer {

    private final RatingService ratingService;

    public BookingCompletedConsumer(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @KafkaListener(topics = "booking.completed", groupId = "rating-service")
    public void onCompleted(BookingCompletedEvent event) {
        ratingService.saveCompletedBooking(event.getBookingId(), event.getUserId(),
                event.getDriverId(), event.getFare());
    }
}
