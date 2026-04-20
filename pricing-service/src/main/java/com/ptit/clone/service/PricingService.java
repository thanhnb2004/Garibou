package com.ptit.clone.service;

import com.ptit.clone.config.PricingProperties;
import com.ptit.clone.dto.EstimateRequest;
import com.ptit.clone.dto.EstimateResponse;
import com.ptit.clone.dto.FareResponse;
import com.ptit.clone.entity.TripRecord;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.repository.TripRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PricingService {

    private final PricingProperties pricingProperties;
    private final HaversineService haversine;
    private final SurgeService surgeService;
    private final TripRecordRepository tripRecordRepository;

    public PricingService(PricingProperties pricingProperties,
                          HaversineService haversine,
                          SurgeService surgeService,
                          TripRecordRepository tripRecordRepository) {
        this.pricingProperties   = pricingProperties;
        this.haversine           = haversine;
        this.surgeService        = surgeService;
        this.tripRecordRepository = tripRecordRepository;
    }

    // ── API 1: Ước tính giá trước chuyến ────────────────────────────────────

    @Transactional(readOnly = true)
    public EstimateResponse estimate(EstimateRequest request) {
        double distanceKm  = haversine.distanceKm(
                request.getPickupLat(), request.getPickupLng(),
                request.getDropoffLat(), request.getDropoffLng());
        double durationMin = haversine.estimateDurationMin(distanceKm);

        BigDecimal surge  = surgeService.getSurgeMultiplier(request.getPickupLat(), request.getPickupLng());
        String gridId     = surgeService.getGridId(request.getPickupLat(), request.getPickupLng());

        Map<String, PricingProperties.VehicleRate> vehicles = pricingProperties.getVehicles();
        List<EstimateResponse.VehicleEstimate> estimates = new ArrayList<>();

        // Nếu vehicleType cụ thể → chỉ tính cho loại đó; null → tất cả
        if (request.getVehicleType() != null) {
            String key = request.getVehicleType().toUpperCase();
            PricingProperties.VehicleRate rate = pricingProperties.getRateFor(key);
            estimates.add(buildVehicleEstimate(key, rate, distanceKm, durationMin, surge));
        } else {
            for (Map.Entry<String, PricingProperties.VehicleRate> entry : vehicles.entrySet()) {
                estimates.add(buildVehicleEstimate(entry.getKey(), entry.getValue(), distanceKm, durationMin, surge));
            }
        }

        return new EstimateResponse(
                round(distanceKm, 2),
                round(durationMin, 1),
                surge.doubleValue(),
                gridId,
                estimates
        );
    }

    // ── API 2: Tính cước chính xác sau chuyến ────────────────────────────────

    @Transactional(readOnly = true)
    public FareResponse calculateExact(Long bookingId, String vehicleType) {
        if (!tripRecordRepository.existsByBookingId(bookingId)) {
            throw new AppException(HttpStatus.NOT_FOUND,
                    "No trip records found for booking: " + bookingId);
        }

        // Lấy toàn bộ GPS points, tính tổng quãng đường thực tế
        List<TripRecord> records = tripRecordRepository
                .findByBookingIdOrderByRecordedAtAsc(bookingId);

        List<double[]> points = records.stream()
                .map(r -> new double[]{r.getLat(), r.getLng()})
                .toList();

        double actualDistanceKm = haversine.totalDistanceKm(points);

        // Thời gian thực tế từ TimescaleDB
        double actualDurationMin = tripRecordRepository
                .findDurationMinutesByBookingId(bookingId)
                .orElse(0.0);

        // Pickup coords từ điểm đầu tiên để lấy surge
        double pickupLat = records.getFirst().getLat();
        double pickupLng = records.getFirst().getLng();
        BigDecimal surge = surgeService.getSurgeMultiplier(pickupLat, pickupLng);

        PricingProperties.VehicleRate rate = pricingProperties.getRateFor(vehicleType);

        BigDecimal distanceFare = rate.getPerKm()
                .multiply(BigDecimal.valueOf(actualDistanceKm))
                .setScale(0, RoundingMode.HALF_UP);

        BigDecimal timeFare = rate.getPerMin()
                .multiply(BigDecimal.valueOf(actualDurationMin))
                .setScale(0, RoundingMode.HALF_UP);

        BigDecimal totalFare = rate.getBaseFare()
                .add(distanceFare)
                .add(timeFare)
                .multiply(surge)
                .setScale(0, RoundingMode.HALF_UP);

        return new FareResponse(
                bookingId,
                vehicleType == null ? "STANDARD" : vehicleType.toUpperCase(),
                round(actualDistanceKm, 2),
                round(actualDurationMin, 1),
                surge.doubleValue(),
                rate.getBaseFare(),
                distanceFare,
                timeFare,
                totalFare
        );
    }

    // ── Dùng cho Saga (calculate-fare command) ───────────────────────────────

    /**
     * Tính giá dùng GPS points thực tế nếu có; fallback sang Haversine nếu chưa có tracking.
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateFareForSaga(Long bookingId, double pickupLat, double pickupLng,
                                            double dropoffLat, double dropoffLng, String vehicleType) {
        if (tripRecordRepository.existsByBookingId(bookingId)) {
            return calculateExact(bookingId, vehicleType).getTotalFare();
        }
        // Fallback: Haversine estimate
        BigDecimal surge = surgeService.getSurgeMultiplier(pickupLat, pickupLng);
        PricingProperties.VehicleRate rate = pricingProperties.getRateFor(vehicleType);
        double distKm  = haversine.distanceKm(pickupLat, pickupLng, dropoffLat, dropoffLng);
        double durMin  = haversine.estimateDurationMin(distKm);
        return rate.getBaseFare()
                .add(rate.getPerKm().multiply(BigDecimal.valueOf(distKm)))
                .add(rate.getPerMin().multiply(BigDecimal.valueOf(durMin)))
                .multiply(surge)
                .setScale(0, RoundingMode.HALF_UP);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private EstimateResponse.VehicleEstimate buildVehicleEstimate(
            String vehicleType, PricingProperties.VehicleRate rate,
            double distanceKm, double durationMin, BigDecimal surge) {

        BigDecimal estimated = rate.getBaseFare()
                .add(rate.getPerKm().multiply(BigDecimal.valueOf(distanceKm)))
                .add(rate.getPerMin().multiply(BigDecimal.valueOf(durationMin)))
                .multiply(surge)
                .setScale(0, RoundingMode.HALF_UP);

        return new EstimateResponse.VehicleEstimate(vehicleType, rate.getBaseFare(), estimated);
    }

    private double round(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }
}
