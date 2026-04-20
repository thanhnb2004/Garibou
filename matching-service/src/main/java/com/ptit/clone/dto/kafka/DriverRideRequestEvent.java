package com.ptit.clone.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DriverRideRequestEvent {

    private Long bookingId;
    private Long driverId;
    private Double pickupLat;
    private Double pickupLng;
    private String pickupAddress;
    private String dropoffAddress;
    private double distanceKm;
    // Driver có 30s để phản hồi
    private int timeoutSeconds = 30;
}
