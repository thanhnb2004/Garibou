package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.DriverStatusEvent;
import com.ptit.clone.service.DriverGeoService;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DriverStatusConsumer {

    private static final String GEO_ALL_KEY = "driver:geo:ALL";

    private final DriverGeoService driverGeoService;
    private final RedisTemplate<String, String> redisTemplate;

    public DriverStatusConsumer(DriverGeoService driverGeoService,
                                RedisTemplate<String, String> redisTemplate) {
        this.driverGeoService = driverGeoService;
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(topics = "driver.status", groupId = "matching-service")
    public void onStatus(DriverStatusEvent event) {
        if (event.isOnline()) {
            driverGeoService.updateDriverStatus(event.getDriverId(), "AVAILABLE");
            if (event.getLat() != null && event.getLng() != null) {
                redisTemplate.opsForGeo().add(GEO_ALL_KEY,
                        new Point(event.getLng(), event.getLat()),
                        String.valueOf(event.getDriverId()));
            }
        } else {
            driverGeoService.updateDriverStatus(event.getDriverId(), "OFFLINE");
            redisTemplate.opsForGeo().remove(GEO_ALL_KEY, String.valueOf(event.getDriverId()));
        }
    }
}
