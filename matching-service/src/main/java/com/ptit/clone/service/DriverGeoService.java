package com.ptit.clone.service;

import com.ptit.clone.model.DriverCandidate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Redis GEO key scheme:
 *   driver:geo:MOTORBIKE  → GEO set, member = driverId (String)
 *   driver:geo:CAR        → GEO set, member = driverId (String)
 *   driver:geo:ALL        → GEO set, tất cả tài xế (dùng khi vehicleType = null)
 *
 * Redis Hash key scheme:
 *   driver:info:{driverId} → { status, rating, acceptanceRate }
 */
@Service
public class DriverGeoService {

    private static final Logger log = LoggerFactory.getLogger(DriverGeoService.class);

    static final String GEO_KEY_PREFIX   = "driver:geo:";
    static final String INFO_KEY_PREFIX  = "driver:info:";
    static final String STATUS_AVAILABLE = "AVAILABLE";
    static final int    SEARCH_RADIUS_KM = 5;
    static final int    MAX_RESULTS      = 20;

    private final RedisTemplate<String, String> redisTemplate;

    public DriverGeoService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Bước 1: GEOSEARCH tìm tối đa 20 tài xế trong bán kính 5km,
     * sắp xếp tăng dần theo khoảng cách.
     * Bước 2: Lọc chỉ lấy tài xế AVAILABLE.
     * Trả về danh sách DriverCandidate chưa tính điểm.
     */
    public List<DriverCandidate> findAvailableNearbyDrivers(double lat, double lng,
                                                             String vehicleType) {
        String geoKey = GEO_KEY_PREFIX + resolveVehicleTypeKey(vehicleType);
        GeoOperations<String, String> geoOps = redisTemplate.opsForGeo();

        GeoResults<RedisGeoCommands.GeoLocation<String>> results;
        try {
            Circle circle = new Circle(new Point(lng, lat),
                    new Distance(SEARCH_RADIUS_KM, Metrics.KILOMETERS));
            RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs
                    .newGeoRadiusArgs().includeDistance().sortAscending().limit(MAX_RESULTS);
            results = geoOps.radius(geoKey, circle, args);
        } catch (Exception e) {
            log.error("Redis GEOSEARCH failed for key [{}]: {}", geoKey, e.getMessage());
            return List.of();
        }

        if (results == null || results.getContent().isEmpty()) {
            log.info("No drivers found within {}km for vehicleType [{}]", SEARCH_RADIUS_KM, vehicleType);
            return List.of();
        }

        List<DriverCandidate> candidates = new ArrayList<>();
        for (var result : results.getContent()) {
            String driverIdStr = result.getContent().getName();
            double distanceKm  = result.getDistance().getValue();

            Long driverId;
            try {
                driverId = Long.parseLong(driverIdStr);
            } catch (NumberFormatException e) {
                log.warn("Invalid driverId in GEO set: {}", driverIdStr);
                continue;
            }

            Map<Object, Object> info = redisTemplate.opsForHash()
                    .entries(INFO_KEY_PREFIX + driverId);

            if (info.isEmpty()) {
                log.debug("No info found for driver [{}], skipping", driverId);
                continue;
            }

            // Bước 2: chỉ lấy AVAILABLE
            String status = (String) info.getOrDefault("status", "");
            if (!STATUS_AVAILABLE.equals(status)) {
                continue;
            }

            double rating        = parseDouble(info.get("rating"), 4.0);
            double acceptanceRate = parseDouble(info.get("acceptanceRate"), 0.8);

            candidates.add(new DriverCandidate(driverId, distanceKm, rating, acceptanceRate));
        }

        log.info("Found {} available drivers within {}km for vehicleType [{}]",
                candidates.size(), SEARCH_RADIUS_KM, vehicleType);
        return candidates;
    }

    /**
     * Đăng ký vị trí tài xế vào Redis GEO (gọi khi tài xế online/update vị trí).
     * Called bởi driver-service qua Kafka event.
     */
    public void updateDriverLocation(Long driverId, double lat, double lng, String vehicleType) {
        String geoKey = GEO_KEY_PREFIX + resolveVehicleTypeKey(vehicleType);
        redisTemplate.opsForGeo().add(geoKey, new org.springframework.data.geo.Point(lng, lat),
                String.valueOf(driverId));
        // Đồng thời thêm vào key ALL để hỗ trợ search không lọc loại xe
        redisTemplate.opsForGeo().add(GEO_KEY_PREFIX + "ALL",
                new org.springframework.data.geo.Point(lng, lat), String.valueOf(driverId));
    }

    /**
     * Cập nhật trạng thái tài xế trong Redis Hash.
     */
    public void updateDriverStatus(Long driverId, String status) {
        redisTemplate.opsForHash().put(INFO_KEY_PREFIX + driverId, "status", status);
    }

    private String resolveVehicleTypeKey(String vehicleType) {
        if (vehicleType == null || vehicleType.isBlank()) return "ALL";
        return vehicleType.toUpperCase();
    }

    private double parseDouble(Object value, double defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
