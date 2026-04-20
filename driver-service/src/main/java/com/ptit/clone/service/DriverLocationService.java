package com.ptit.clone.service;

import com.ptit.clone.dto.kafka.DriverLocationEvent;
import com.ptit.clone.dto.kafka.DriverStatusEvent;
import com.ptit.clone.entity.Driver;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.kafka.producer.DriverEventProducer;
import com.ptit.clone.repository.DriverRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DriverLocationService {

    private final DriverRepository driverRepository;
    private final DriverEventProducer producer;

    public DriverLocationService(DriverRepository driverRepository, DriverEventProducer producer) {
        this.driverRepository = driverRepository;
        this.producer = producer;
    }

    public void updateLocation(Long driverId, Double lat, Double lng) {
        if (!driverRepository.existsById(driverId)) {
            throw new AppException(HttpStatus.NOT_FOUND, "Driver not found: " + driverId);
        }
        producer.publishDriverLocation(new DriverLocationEvent(driverId, lat, lng, Instant.now()));
    }

    @Transactional
    public void updateStatus(Long driverId, boolean online, Double lat, Double lng) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Driver not found: " + driverId));
        driver.setStatus(online ? Driver.Status.AVAILABLE : Driver.Status.OFFLINE);
        driverRepository.save(driver);
        producer.publishDriverStatus(new DriverStatusEvent(driverId, online, lat, lng));
    }
}
