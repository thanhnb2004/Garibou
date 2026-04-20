package com.ptit.clone.service;

import com.ptit.clone.dto.kafka.BookingRequestedEvent;
import com.ptit.clone.dto.kafka.DriverResponseEvent;
import com.ptit.clone.dto.kafka.DriverRideRequestEvent;
import com.ptit.clone.dto.kafka.MatchingResultEvent;
import com.ptit.clone.kafka.producer.MatchingResultProducer;
import com.ptit.clone.model.DriverCandidate;
import com.ptit.clone.model.MatchingAttempt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);
    private static final String PENDING_SET_KEY = "matching:pending";

    private final DriverGeoService geoService;
    private final DriverScoringService scoringService;
    private final DistributedLockService lockService;
    private final MatchingAttemptService attemptService;
    private final MatchingResultProducer producer;
    private final RedisTemplate<String, String> redisTemplate;

    public MatchingService(DriverGeoService geoService,
                           DriverScoringService scoringService,
                           DistributedLockService lockService,
                           MatchingAttemptService attemptService,
                           MatchingResultProducer producer,
                           RedisTemplate<String, String> redisTemplate) {
        this.geoService     = geoService;
        this.scoringService = scoringService;
        this.lockService    = lockService;
        this.attemptService = attemptService;
        this.producer       = producer;
        this.redisTemplate  = redisTemplate;
    }

    // ── Entry point: booking.requested consumed ──────────────────────────────

    public void startMatching(BookingRequestedEvent event) {
        log.info("Start matching for booking [{}]", event.getBookingId());

        MatchingAttempt attempt = MatchingAttempt.create(
                event.getBookingId(),
                event.getPickupLat(), event.getPickupLng(),
                event.getDropoffLat(), event.getDropoffLng(),
                event.getVehicleType()
        );
        attemptService.save(attempt);
        tryNextDriver(attempt);
    }

    // ── Driver response received ─────────────────────────────────────────────

    public void onDriverResponse(DriverResponseEvent event) {
        attemptService.find(event.getBookingId()).ifPresentOrElse(attempt -> {

            // Idempotency: chỉ xử lý nếu đang chờ đúng tài xế này
            if (!event.getDriverId().equals(attempt.getCurrentDriverId())) {
                log.warn("Response from unexpected driver [{}] for booking [{}], ignoring",
                        event.getDriverId(), event.getBookingId());
                return;
            }

            if (event.getDecision() == DriverResponseEvent.Decision.ACCEPTED) {
                onDriverAccepted(attempt, event.getDriverId());
            } else {
                onDriverRejected(attempt, event.getDriverId());
            }

        }, () -> log.warn("No matching attempt found for booking [{}]", event.getBookingId()));
    }

    // ── Timeout check: @Scheduled mỗi 10s quét các attempt bị timeout ────────

    @Scheduled(fixedDelay = 10_000)
    public void checkTimeouts() {
        Set<String> pending = redisTemplate.opsForSet().members(PENDING_SET_KEY);
        if (pending == null || pending.isEmpty()) return;

        for (String raw : pending) {
            try {
                Long bookingId = Long.parseLong(raw);
                attemptService.find(bookingId).ifPresent(attempt -> {
                    if (attempt.isDriverTimedOut()) {
                        log.info("Driver [{}] timed out for booking [{}], retrying",
                                attempt.getCurrentDriverId(), bookingId);
                        onDriverRejected(attempt, attempt.getCurrentDriverId());
                    }
                });
            } catch (NumberFormatException e) {
                log.warn("Invalid bookingId in pending set: {}", raw);
            }
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void tryNextDriver(MatchingAttempt attempt) {
        if (attempt.hasExceededMaxTries()) {
            failMatching(attempt, "NO_DRIVER_FOUND");
            return;
        }

        // Bước 1: tìm tài xế lân cận qua Redis GEO
        List<DriverCandidate> candidates = geoService.findAvailableNearbyDrivers(
                attempt.getPickupLat(), attempt.getPickupLng(), attempt.getVehicleType());

        // Lọc bỏ những tài xế đã thử
        candidates.removeIf(c -> attempt.getTriedDriverIds().contains(c.getDriverId()));

        if (candidates.isEmpty()) {
            log.info("No more available candidates for booking [{}]", attempt.getBookingId());
            failMatching(attempt, "NO_DRIVER_AVAILABLE");
            return;
        }

        // Bước 2: tính điểm, sắp xếp
        List<DriverCandidate> ranked = scoringService.scoreAndSort(candidates);

        // Bước 3: thử lock từng tài xế theo thứ tự điểm
        for (DriverCandidate driver : ranked) {
            boolean locked = lockService.tryLock(
                    driver.getDriverId(),
                    attempt.getBookingId(),
                    MatchingAttempt.LOCK_TTL_SECONDS
            );

            if (!locked) continue; // tài xế bị lock bởi instance khác → bỏ qua

            // Lock thành công → cập nhật attempt
            attempt.setCurrentDriverId(driver.getDriverId());
            attempt.setStartTimeMs(System.currentTimeMillis());
            attempt.setTryCount(attempt.getTryCount() + 1);
            attempt.getTriedDriverIds().add(driver.getDriverId());
            attemptService.save(attempt);
            addToPendingSet(attempt.getBookingId());

            // Gửi yêu cầu đến tài xế
            producer.sendRideRequestToDriver(new DriverRideRequestEvent(
                    attempt.getBookingId(),
                    driver.getDriverId(),
                    attempt.getPickupLat(), attempt.getPickupLng(),
                    null, null,
                    driver.getDistanceKm(),
                    MatchingAttempt.DRIVER_TIMEOUT_SECONDS
            ));

            log.info("Ride request sent to driver [{}] score=[{:.3f}] booking=[{}] attempt=[{}/{}]",
                    driver.getDriverId(), driver.getScore(),
                    attempt.getBookingId(), attempt.getTryCount(), MatchingAttempt.MAX_TRIES);
            return;
        }

        // Tất cả candidates đều bị lock bởi instance khác
        failMatching(attempt, "ALL_DRIVERS_BUSY");
    }

    private void onDriverAccepted(MatchingAttempt attempt, Long driverId) {
        log.info("Driver [{}] ACCEPTED booking [{}]", driverId, attempt.getBookingId());

        geoService.updateDriverStatus(driverId, "BUSY");
        attemptService.delete(attempt.getBookingId());
        removeFromPendingSet(attempt.getBookingId());

        producer.sendMatchingResult(MatchingResultEvent.success(attempt.getBookingId(), driverId));
    }

    private void onDriverRejected(MatchingAttempt attempt, Long driverId) {
        log.info("Driver [{}] REJECTED/TIMEOUT booking [{}]", driverId, attempt.getBookingId());

        lockService.releaseLock(driverId, attempt.getBookingId());
        attempt.setCurrentDriverId(null);
        attempt.setStartTimeMs(0);
        attemptService.save(attempt);

        tryNextDriver(attempt);
    }

    private void failMatching(MatchingAttempt attempt, String reason) {
        log.warn("Matching FAILED for booking [{}]: {}", attempt.getBookingId(), reason);
        attemptService.delete(attempt.getBookingId());
        removeFromPendingSet(attempt.getBookingId());
        producer.sendMatchingResult(MatchingResultEvent.failure(attempt.getBookingId(), reason));
    }

    private void addToPendingSet(Long bookingId) {
        redisTemplate.opsForSet().add(PENDING_SET_KEY, String.valueOf(bookingId));
    }

    private void removeFromPendingSet(Long bookingId) {
        redisTemplate.opsForSet().remove(PENDING_SET_KEY, String.valueOf(bookingId));
    }
}
