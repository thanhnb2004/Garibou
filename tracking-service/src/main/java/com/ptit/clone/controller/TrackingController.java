package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.LocationResponse;
import com.ptit.clone.service.TrackingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/driver/{driverId}")
    public ApiResponse<LocationResponse> driver(@PathVariable Long driverId) {
        return ApiResponse.ok(trackingService.getDriverLocation(driverId));
    }

    @GetMapping("/booking/{bookingId}")
    public ApiResponse<LocationResponse> booking(@PathVariable Long bookingId) {
        return ApiResponse.ok(trackingService.getBookingLocation(bookingId));
    }
}
