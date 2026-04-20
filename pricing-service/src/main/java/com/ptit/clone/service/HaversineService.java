package com.ptit.clone.service;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Tính khoảng cách great-circle giữa hai điểm GPS bằng Haversine formula.
 *
 * d = 2R × arcsin( √( sin²(Δφ/2) + cos(φ₁)·cos(φ₂)·sin²(Δλ/2) ) )
 *
 * R = 6371 km (bán kính trái đất trung bình)
 */
@Service
public class HaversineService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Khoảng cách giữa hai điểm (km).
     */
    public double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Tổng quãng đường thực tế từ danh sách GPS points liên tiếp.
     * Dùng cho exact fare calculation từ tracking data.
     */
    public double totalDistanceKm(List<double[]> points) {
        if (points == null || points.size() < 2) return 0.0;

        double total = 0.0;
        for (int i = 0; i < points.size() - 1; i++) {
            total += distanceKm(
                    points.get(i)[0], points.get(i)[1],
                    points.get(i + 1)[0], points.get(i + 1)[1]
            );
        }
        return total;
    }

    /**
     * Ước tính thời gian di chuyển dựa trên khoảng cách.
     * Tốc độ trung bình 30 km/h trong đô thị.
     */
    public double estimateDurationMin(double distanceKm) {
        return (distanceKm / 30.0) * 60.0;
    }
}
