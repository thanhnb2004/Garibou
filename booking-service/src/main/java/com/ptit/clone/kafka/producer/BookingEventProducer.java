package com.ptit.clone.kafka.producer;

import com.ptit.clone.dto.kafka.*;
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
    public static final String TOPIC_BOOKING_DRIVER_ARRIVED = "booking.driver-arrived";
    public static final String TOPIC_BOOKING_PICKUP       = "booking.pickup";
    public static final String TOPIC_BOOKING_ONGOING      = "booking.ongoing";
    public static final String TOPIC_BOOKING_COMPLETED    = "booking.completed";
    public static final String TOPIC_BOOKING_CANCELLED    = "booking.cancelled";

    // Saga command topics
    public static final String TOPIC_SAGA_CALCULATE_FARE  = "saga.calculate-fare";
    public static final String TOPIC_SAGA_DEBIT_PASSENGER = "saga.debit-passenger";
    public static final String TOPIC_SAGA_CREDIT_DRIVER   = "saga.credit-driver";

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

    public void publishDriverArrived(Long bookingId) {
        send(TOPIC_BOOKING_DRIVER_ARRIVED, bookingId.toString(), bookingId);
    }

    public void publishPickup(Long bookingId) {
        send(TOPIC_BOOKING_PICKUP, bookingId.toString(), bookingId);
    }

    public void publishOngoing(Long bookingId) {
        send(TOPIC_BOOKING_ONGOING, bookingId.toString(), bookingId);
    }

    public void publishCompleted(Booking booking) {
        BookingCompletedEvent event = new BookingCompletedEvent(
                booking.getId(), booking.getUserId(), booking.getDriverId(), booking.getFare());
        send(TOPIC_BOOKING_COMPLETED, booking.getId().toString(), event);
    }

    public void publishCancelled(Long bookingId, String reason) {
        send(TOPIC_BOOKING_CANCELLED, bookingId.toString(),
                new MatchingResultEvent(bookingId, null, false, reason));
    }

    // --- Saga commands ---

    public void sendCalculateFare(Booking booking) {
        CalculateFareCommand cmd = new CalculateFareCommand(
                booking.getId(),
                booking.getPickupLat(), booking.getPickupLng(),
                booking.getDropoffLat(), booking.getDropoffLng()
        );
        send(TOPIC_SAGA_CALCULATE_FARE, booking.getId().toString(), cmd);
    }

    public void sendDebitPassenger(Booking booking) {
        DebitPassengerCommand cmd = new DebitPassengerCommand(
                booking.getId(), booking.getUserId(),
                booking.getDriverId(), booking.getFare()
        );
        send(TOPIC_SAGA_DEBIT_PASSENGER, booking.getId().toString(), cmd);
    }

    public void sendCreditDriver(Booking booking) {
        CreditDriverCommand cmd = new CreditDriverCommand(
                booking.getId(), booking.getDriverId(), booking.getFare()
        );
        send(TOPIC_SAGA_CREDIT_DRIVER, booking.getId().toString(), cmd);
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
