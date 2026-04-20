package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.EstimateRequest;
import com.ptit.clone.dto.EstimateResponse;
import com.ptit.clone.dto.FareResponse;
import com.ptit.clone.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    /**
     * API 1: Ước tính giá trước chuyến đi.
     * Dùng Haversine để tính khoảng cách thẳng + surge từ Redis.
     *
     * POST /api/pricing/estimate
     */
    @PostMapping("/estimate")
    public ResponseEntity<ApiResponse<EstimateResponse>> estimate(
            @Valid @RequestBody EstimateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Estimate calculated",
                pricingService.estimate(request)));
    }

    /**
     * API 2: Tính cước chính xác sau chuyến đi.
     * Dùng GPS points thực tế từ TimescaleDB.
     *
     * GET /api/pricing/fare/{bookingId}?vehicleType=STANDARD
     */
    @GetMapping("/fare/{bookingId}")
    public ResponseEntity<ApiResponse<FareResponse>> calculateExact(
            @PathVariable Long bookingId,
            @RequestParam(defaultValue = "STANDARD") String vehicleType) {
        return ResponseEntity.ok(ApiResponse.ok("Fare calculated",
                pricingService.calculateExact(bookingId, vehicleType)));
    }
}
