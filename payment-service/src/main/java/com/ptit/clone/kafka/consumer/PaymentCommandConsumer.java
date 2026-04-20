package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.CreditDriverCommand;
import com.ptit.clone.dto.kafka.DebitPassengerCommand;
import com.ptit.clone.dto.kafka.PaymentResultEvent;
import com.ptit.clone.kafka.producer.PaymentEventProducer;
import com.ptit.clone.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentCommandConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentCommandConsumer.class);

    private final WalletService walletService;
    private final PaymentEventProducer producer;

    public PaymentCommandConsumer(WalletService walletService, PaymentEventProducer producer) {
        this.walletService = walletService;
        this.producer = producer;
    }

    @KafkaListener(topics = "saga.debit-passenger", groupId = "${spring.kafka.consumer.group-id}")
    public void onDebit(DebitPassengerCommand cmd) {
        log.info("Debit command received for booking [{}]: user={}, amount={}",
                cmd.getBookingId(), cmd.getUserId(), cmd.getAmount());

        WalletService.DebitResult result;
        try {
            result = walletService.debit(cmd.getUserId(), cmd.getAmount(), cmd.getBookingId());
        } catch (Exception e) {
            log.error("Debit failed for booking [{}]: {}", cmd.getBookingId(), e.getMessage());
            result = new WalletService.DebitResult(false, e.getMessage());
        }

        producer.publishDebitResult(new PaymentResultEvent(
                cmd.getBookingId(), cmd.getUserId(), cmd.getDriverId(), cmd.getAmount(),
                result.success(), result.failReason(), PaymentResultEvent.Type.DEBIT_RESULT));
    }

    @KafkaListener(topics = "saga.credit-driver", groupId = "${spring.kafka.consumer.group-id}")
    public void onCredit(CreditDriverCommand cmd) {
        log.info("Credit command received for booking [{}]: driver={}, amount={}",
                cmd.getBookingId(), cmd.getDriverId(), cmd.getAmount());

        boolean success = true;
        String reason = null;
        try {
            walletService.credit(cmd.getDriverId(), cmd.getAmount(), cmd.getBookingId());
        } catch (Exception e) {
            log.error("Credit failed for booking [{}]: {}", cmd.getBookingId(), e.getMessage());
            success = false;
            reason = e.getMessage();
        }

        producer.publishCreditResult(new PaymentResultEvent(
                cmd.getBookingId(), null, cmd.getDriverId(), cmd.getAmount(),
                success, reason, PaymentResultEvent.Type.CREDIT_RESULT));
    }
}
