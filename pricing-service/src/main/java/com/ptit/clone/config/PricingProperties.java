package com.ptit.clone.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Đọc từ Spring Cloud Config:
 *
 * pricing:
 *   vehicles:
 *     STANDARD:
 *       base-fare: 8000
 *       per-km: 4000
 *       per-min: 600
 *     PREMIUM:
 *       base-fare: 12000
 *       per-km: 7000
 *       per-min: 900
 *   surge:
 *     default-multiplier: 1.0
 */
@Component
@ConfigurationProperties(prefix = "pricing")
@Getter
@Setter
public class PricingProperties {

    private Map<String, VehicleRate> vehicles = new HashMap<>();
    private SurgeConfig surge = new SurgeConfig();

    @Getter
    @Setter
    public static class VehicleRate {
        /** Giá mở cửa (₫) */
        private BigDecimal baseFare = BigDecimal.valueOf(8000);
        /** Giá mỗi km (₫) */
        private BigDecimal perKm = BigDecimal.valueOf(4000);
        /** Giá mỗi phút (₫) */
        private BigDecimal perMin = BigDecimal.valueOf(600);
    }

    @Getter
    @Setter
    public static class SurgeConfig {
        /** Hệ số surge mặc định khi không có cache */
        private BigDecimal defaultMultiplier = BigDecimal.ONE;
    }

    /**
     * Trả về rate của vehicleType, fallback về STANDARD nếu không tìm thấy.
     */
    public VehicleRate getRateFor(String vehicleType) {
        return vehicles.getOrDefault(
                vehicleType == null ? "STANDARD" : vehicleType.toUpperCase(),
                vehicles.getOrDefault("STANDARD", defaultStandardRate())
        );
    }

    private VehicleRate defaultStandardRate() {
        VehicleRate r = new VehicleRate();
        r.baseFare = BigDecimal.valueOf(8000);
        r.perKm    = BigDecimal.valueOf(4000);
        r.perMin   = BigDecimal.valueOf(600);
        return r;
    }
}
