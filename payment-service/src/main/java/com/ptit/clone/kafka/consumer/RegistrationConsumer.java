package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.DriverRegisteredEvent;
import com.ptit.clone.dto.kafka.UserRegisteredEvent;
import com.ptit.clone.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationConsumer {

    private static final Logger log = LoggerFactory.getLogger(RegistrationConsumer.class);

    private final WalletService walletService;

    public RegistrationConsumer(WalletService walletService) {
        this.walletService = walletService;
    }

    @KafkaListener(topics = "user.registered", groupId = "${spring.kafka.consumer.group-id}")
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("User registered event: userId={}", event.getUserId());
        walletService.seedUserWallet(event.getUserId());
    }

    @KafkaListener(topics = "driver.registered", groupId = "${spring.kafka.consumer.group-id}")
    public void onDriverRegistered(DriverRegisteredEvent event) {
        log.info("Driver registered event: driverId={}", event.getDriverId());
        walletService.seedDriverWallet(event.getDriverId());
    }
}
