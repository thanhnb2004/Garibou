package com.ptit.clone.service;

import com.ptit.clone.dto.LocationResponse;
import com.ptit.clone.exception.AppException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
public class TrackingService {

    private static final Duration TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redis;

    public TrackingService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void updateLocation(Long driverId, Double lat, Double lng) {
        String key = locKey(driverId);
        redis.opsForHash().putAll(key, Map.of(
                "lat", String.valueOf(lat),
                "lng", String.valueOf(lng),
                "ts", String.valueOf(System.currentTimeMillis())
        ));
        redis.expire(key, TTL);
    }

    public void bindBookingDriver(Long bookingId, Long driverId) {
        redis.opsForValue().set(bookingKey(bookingId), driverId.toString(), TTL.plusMinutes(30));
    }

    public LocationResponse getDriverLocation(Long driverId) {
        String key = locKey(driverId);
        Map<Object, Object> entries = redis.opsForHash().entries(key);
        if (entries.isEmpty()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Không có vị trí cho driverId=" + driverId);
        }
        return new LocationResponse(
                driverId,
                Double.parseDouble(entries.get("lat").toString()),
                Double.parseDouble(entries.get("lng").toString()),
                Long.parseLong(entries.get("ts").toString())
        );
    }

    public LocationResponse getBookingLocation(Long bookingId) {
        String driverIdStr = redis.opsForValue().get(bookingKey(bookingId));
        if (driverIdStr == null) {
            throw new AppException(HttpStatus.NOT_FOUND, "Booking chưa ghép tài xế: " + bookingId);
        }
        return getDriverLocation(Long.parseLong(driverIdStr));
    }

    private String locKey(Long driverId) { return "driver:loc:" + driverId; }
    private String bookingKey(Long bookingId) { return "booking:driver:" + bookingId; }
}
