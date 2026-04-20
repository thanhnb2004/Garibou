package com.ptit.clone.model;

import lombok.Getter;
import lombok.Setter;

/**
 * In-memory model đại diện cho một tài xế tiềm năng.
 * Dữ liệu lấy từ Redis GEO + Redis Hash, không lưu DB.
 */
@Getter
@Setter
public class DriverCandidate {

    private Long driverId;
    private double distanceKm;
    private double rating;        // 0.0 – 5.0
    private double acceptanceRate; // 0.0 – 1.0
    private double score;          // tính bởi DriverScoringService

    public DriverCandidate(Long driverId, double distanceKm, double rating, double acceptanceRate) {
        this.driverId = driverId;
        this.distanceKm = distanceKm;
        this.rating = rating;
        this.acceptanceRate = acceptanceRate;
    }
}
