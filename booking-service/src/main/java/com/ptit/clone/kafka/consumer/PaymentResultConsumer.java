package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.FareCalculatedEvent;
import com.ptit.clone.dto.kafka.PaymentResultEvent;
import com.ptit.clone.service.SagaOrchestrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultConsumer.class);

    private final SagaOrchestrationService sagaService;

    public PaymentResultConsumer(SagaOrchestrationService sagaService) {
        this.sagaService = sagaService;
    }

    @KafkaListener(topics = "pricing.fare-calculated", groupId = "${spring.kafka.consumer.group-id}")
    public void onFareCalculated(FareCalculatedEvent event) {
        log.info("Fare calculated for booking [{}]: {}", event.getBookingId(), event.getFare());
        sagaService.onFareCalculated(event.getBookingId(), event.getFare());
    }

    @KafkaListener(topics = "payment.debit-result", groupId = "${spring.kafka.consumer.group-id}")
    public void onDebitResult(PaymentResultEvent event) {
        log.info("Debit result for booking [{}]: success={}", event.getBookingId(), event.isSuccess());
        if (event.isSuccess()) {
            sagaService.onDebitSuccess(event.getBookingId());
        } else {
            sagaService.onDebitFailed(event.getBookingId(), event.getFailReason());
        }
    }

    @KafkaListener(topics = "payment.credit-result", groupId = "${spring.kafka.consumer.group-id}")
    public void onCreditResult(PaymentResultEvent event) {
        log.info("Credit result for booking [{}]: success={}", event.getBookingId(), event.isSuccess());
        if (event.isSuccess()) {
            sagaService.onCreditSuccess(event.getBookingId());
        } else {
            sagaService.onCreditFailed(event.getBookingId(), event.getFailReason());
        }
    }
}
