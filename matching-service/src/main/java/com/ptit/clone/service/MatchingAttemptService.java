package com.ptit.clone.service;

import com.ptit.clone.model.MatchingAttempt;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Lưu và đọc MatchingAttempt trong Redis Hash.
 *
 * Key: matching:attempt:{bookingId}
 * TTL: 5 phút (đủ để hoàn thành toàn bộ flow 2 phút + buffer)
 */
@Service
public class MatchingAttemptService {

    private static final String KEY_PREFIX = "matching:attempt:";
    private static final Duration TTL = Duration.ofMinutes(5);

    private final RedisTemplate<String, String> redisTemplate;

    public MatchingAttemptService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void save(MatchingAttempt attempt) {
        String key = KEY_PREFIX + attempt.getBookingId();
        Map<String, String> hash = Map.ofEntries(
                Map.entry("bookingId", String.valueOf(attempt.getBookingId())),
                Map.entry("pickupLat", String.valueOf(attempt.getPickupLat())),
                Map.entry("pickupLng", String.valueOf(attempt.getPickupLng())),
                Map.entry("dropoffLat", String.valueOf(attempt.getDropoffLat())),
                Map.entry("dropoffLng", String.valueOf(attempt.getDropoffLng())),
                Map.entry("vehicleType", attempt.getVehicleType() == null ? "" : attempt.getVehicleType()),
                Map.entry("tryCount", String.valueOf(attempt.getTryCount())),
                Map.entry("triedDriverIds", serializeIds(attempt.getTriedDriverIds())),
                Map.entry("currentDriverId", attempt.getCurrentDriverId() == null ? "" : String.valueOf(attempt.getCurrentDriverId())),
                Map.entry("startTimeMs", String.valueOf(attempt.getStartTimeMs())),
                Map.entry("createdAtMs", String.valueOf(attempt.getCreatedAtMs()))
        );
        redisTemplate.opsForHash().putAll(key, hash);
        redisTemplate.expire(key, TTL);
    }

    public Optional<MatchingAttempt> find(Long bookingId) {
        String key = KEY_PREFIX + bookingId;
        Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);
        if (hash.isEmpty()) return Optional.empty();
        return Optional.of(deserialize(hash));
    }

    public void delete(Long bookingId) {
        redisTemplate.delete(KEY_PREFIX + bookingId);
    }

    private MatchingAttempt deserialize(Map<Object, Object> hash) {
        MatchingAttempt a = new MatchingAttempt();
        a.setBookingId(parseLong(hash.get("bookingId")));
        a.setPickupLat(parseDouble(hash.get("pickupLat")));
        a.setPickupLng(parseDouble(hash.get("pickupLng")));
        a.setDropoffLat(parseDouble(hash.get("dropoffLat")));
        a.setDropoffLng(parseDouble(hash.get("dropoffLng")));
        a.setVehicleType(str(hash.get("vehicleType")));
        a.setTryCount(parseInt(hash.get("tryCount")));
        a.setTriedDriverIds(deserializeIds(str(hash.get("triedDriverIds"))));
        String cur = str(hash.get("currentDriverId"));
        a.setCurrentDriverId(cur.isBlank() ? null : Long.parseLong(cur));
        a.setStartTimeMs(parseLong(hash.get("startTimeMs")));
        a.setCreatedAtMs(parseLong(hash.get("createdAtMs")));
        return a;
    }

    private String serializeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return "";
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Long> deserializeIds(String raw) {
        if (raw == null || raw.isBlank()) return new java.util.ArrayList<>();
        return Arrays.stream(raw.split(","))
                .filter(s -> !s.isBlank())
                .map(Long::parseLong)
                .collect(Collectors.toCollection(java.util.ArrayList::new));
    }

    private String str(Object o) { return o == null ? "" : o.toString(); }
    private long parseLong(Object o) { try { return Long.parseLong(str(o)); } catch (Exception e) { return 0L; } }
    private double parseDouble(Object o) { try { return Double.parseDouble(str(o)); } catch (Exception e) { return 0.0; } }
    private int parseInt(Object o) { try { return Integer.parseInt(str(o)); } catch (Exception e) { return 0; } }
}
