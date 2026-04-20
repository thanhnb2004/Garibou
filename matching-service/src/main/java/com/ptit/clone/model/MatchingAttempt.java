package com.ptit.clone.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Trạng thái tiến trình ghép cho một booking.
 * Serialize thành Redis Hash: matching:attempt:{bookingId}
 */
@Getter
@Setter
public class MatchingAttempt {

    public static final int MAX_TRIES = 3;
    public static final int DRIVER_TIMEOUT_SECONDS = 30;
    public static final int LOCK_TTL_SECONDS = 35;

    private Long bookingId;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private String vehicleType;
    private int tryCount;                    // số lần đã thử
    private List<Long> triedDriverIds;       // tài xế đã thử (bỏ qua lần sau)
    private Long currentDriverId;           // tài xế đang chờ phản hồi
    private long startTimeMs;               // epoch ms lúc bắt đầu attempt hiện tại
    private long createdAtMs;              // epoch ms lúc booking bắt đầu matching

    public MatchingAttempt() {
        this.triedDriverIds = new ArrayList<>();
    }

    public static MatchingAttempt create(Long bookingId, Double pickupLat, Double pickupLng,
                                         Double dropoffLat, Double dropoffLng, String vehicleType) {
        MatchingAttempt attempt = new MatchingAttempt();
        attempt.bookingId = bookingId;
        attempt.pickupLat = pickupLat;
        attempt.pickupLng = pickupLng;
        attempt.dropoffLat = dropoffLat;
        attempt.dropoffLng = dropoffLng;
        attempt.vehicleType = vehicleType;
        attempt.tryCount = 0;
        attempt.createdAtMs = System.currentTimeMillis();
        return attempt;
    }

    public boolean hasExceededMaxTries() {
        return tryCount >= MAX_TRIES;
    }

    public boolean isDriverTimedOut() {
        return currentDriverId != null
                && (System.currentTimeMillis() - startTimeMs) > DRIVER_TIMEOUT_SECONDS * 1000L;
    }
}
