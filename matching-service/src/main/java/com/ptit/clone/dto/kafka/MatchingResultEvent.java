package com.ptit.clone.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchingResultEvent {

    private Long bookingId;
    private Long driverId;
    private boolean matched;
    private String failReason;

    public static MatchingResultEvent success(Long bookingId, Long driverId) {
        return new MatchingResultEvent(bookingId, driverId, true, null);
    }

    public static MatchingResultEvent failure(Long bookingId, String reason) {
        return new MatchingResultEvent(bookingId, null, false, reason);
    }
}
