package com.ptit.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class EstimateResponse {

    private double distanceKm;
    private double estimatedDurationMin;
    private double surgeMultiplier;
    private String gridId;
    private List<VehicleEstimate> estimates;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class VehicleEstimate {
        private String vehicleType;
        private BigDecimal baseFare;
        private BigDecimal estimatedFare;
    }
}
