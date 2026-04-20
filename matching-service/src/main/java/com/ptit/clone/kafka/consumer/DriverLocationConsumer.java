package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.DriverLocationEvent;
import com.ptit.clone.service.DriverGeoService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DriverLocationConsumer {

    private final DriverGeoService driverGeoService;
    private final RedisTemplate<String, String> redisTemplate;

    public DriverLocationConsumer(DriverGeoService driverGeoService,
                                  RedisTemplate<String, String> redisTemplate) {
        this.driverGeoService = driverGeoService;
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(topics = "driver.location", groupId = "matching-service")
    public void onLocation(DriverLocationEvent event) {
        Map<Object, Object> info = redisTemplate.opsForHash().entries("driver:info:" + event.getDriverId());
        String status = info.get("status") == null ? "" : info.get("status").toString();
        if (!"AVAILABLE".equals(status)) return;
        driverGeoService.updateDriverLocation(event.getDriverId(), event.getLat(), event.getLng(), null);
    }
}
