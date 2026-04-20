package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.CalculateFareCommand;
import com.ptit.clone.dto.kafka.FareCalculatedEvent;
import com.ptit.clone.kafka.producer.FareEventProducer;
import com.ptit.clone.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CalculateFareConsumer {

    private static final Logger log = LoggerFactory.getLogger(CalculateFareConsumer.class);

    private final PricingService pricingService;
    private final FareEventProducer producer;

    public CalculateFareConsumer(PricingService pricingService, FareEventProducer producer) {
        this.pricingService = pricingService;
        this.producer       = producer;
    }

    @KafkaListener(topics = "saga.calculate-fare", groupId = "${spring.kafka.consumer.group-id}")
    public void onCalculateFare(CalculateFareCommand command) {
        log.info("Received saga.calculate-fare for bookingId=[{}]", command.getBookingId());
        try {
            BigDecimal fare = pricingService.calculateFareForSaga(
                    command.getBookingId(),
                    command.getPickupLat(), command.getPickupLng(),
                    command.getDropoffLat(), command.getDropoffLng(),
                    command.getVehicleType()
            );
            producer.sendFareCalculated(new FareCalculatedEvent(command.getBookingId(), fare));
            log.info("Fare calculated for bookingId=[{}]: {}", command.getBookingId(), fare);
        } catch (Exception e) {
            log.error("Failed to calculate fare for bookingId=[{}]: {}",
                    command.getBookingId(), e.getMessage());
        }
    }
}
