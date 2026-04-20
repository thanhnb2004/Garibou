package com.ptit.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class FareResponse {

    private Long bookingId;
    private String vehicleType;
    private double actualDistanceKm;
    private double actualDurationMin;
    private double surgeMultiplier;
    private BigDecimal baseFare;
    private BigDecimal distanceFare;
    private BigDecimal timeFare;
    private BigDecimal totalFare;
}
