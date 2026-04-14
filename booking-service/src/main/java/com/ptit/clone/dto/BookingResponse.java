package com.ptit.clone.dto;

import com.ptit.clone.entity.Booking;
import com.ptit.clone.enums.BookingState;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class BookingResponse {

    private Long id;
    private Long userId;
    private Long driverId;
    private Double pickupLat;
    private Double pickupLng;
    private String pickupAddress;
    private Double dropoffLat;
    private Double dropoffLng;
    private String dropoffAddress;
    private BookingState status;
    private BigDecimal fare;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static BookingResponse from(Booking booking) {
        BookingResponse r = new BookingResponse();
        r.id = booking.getId();
        r.userId = booking.getUserId();
        r.driverId = booking.getDriverId();
        r.pickupLat = booking.getPickupLat();
        r.pickupLng = booking.getPickupLng();
        r.pickupAddress = booking.getPickupAddress();
        r.dropoffLat = booking.getDropoffLat();
        r.dropoffLng = booking.getDropoffLng();
        r.dropoffAddress = booking.getDropoffAddress();
        r.status = booking.getStatus();
        r.fare = booking.getFare();
        r.cancelReason = booking.getCancelReason();
        r.createdAt = booking.getCreatedAt();
        r.updatedAt = booking.getUpdatedAt();
        return r;
    }
}
