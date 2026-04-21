package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.BookingRequestedEvent;
import com.ptit.clone.dto.kafka.MatchingResultEvent;
import com.ptit.clone.entity.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventProducer.class);

    // Booking lifecycle topics
    public static final String TOPIC_BOOKING_REQUESTED    = "booking.requested";
    public static final String TOPIC_BOOKING_MATCHED      = "booking.matched";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BookingEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishBookingRequested(Booking booking) {
        BookingRequestedEvent event = new BookingRequestedEvent(
                booking.getId(), booking.getUserId(),
                booking.getPickupLat(), booking.getPickupLng(),
                booking.getDropoffLat(), booking.getDropoffLng(),
                booking.getPickupAddress(), booking.getDropoffAddress()
        );
        send(TOPIC_BOOKING_REQUESTED, booking.getId().toString(), event);
    }

    public void publishBookingMatched(Long bookingId, Long driverId) {
        send(TOPIC_BOOKING_MATCHED, bookingId.toString(),
                new MatchingResultEvent(bookingId, driverId, true, null));
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish to topic [{}] key [{}]: {}", topic, key, ex.getMessage());
                    } else {
                        log.debug("Published to topic [{}] key [{}]", topic, key);
                    }
                });
    }
}
