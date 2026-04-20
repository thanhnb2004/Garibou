package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.LocationRequest;
import com.ptit.clone.dto.StatusRequest;
import com.ptit.clone.service.DriverLocationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverLocationService locationService;

    public DriverController(DriverLocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/me/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @RequestHeader("X-User-Id") Long driverId,
            @Valid @RequestBody LocationRequest request
    ) {
        locationService.updateLocation(driverId, request.getLat(), request.getLng());
        return ResponseEntity.ok(ApiResponse.ok("Location updated", null));
    }

    @PatchMapping("/me/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @RequestHeader("X-User-Id") Long driverId,
            @Valid @RequestBody StatusRequest request
    ) {
        locationService.updateStatus(driverId, request.getOnline(), request.getLat(), request.getLng());
        return ResponseEntity.ok(ApiResponse.ok("Status updated", null));
    }
}
