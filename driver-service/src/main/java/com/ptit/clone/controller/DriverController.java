package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.DriverResponseRequest;
import com.ptit.clone.dto.LocationRequest;
import com.ptit.clone.dto.StatusRequest;
import com.ptit.clone.dto.kafka.DriverResponseEvent;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.kafka.producer.DriverEventProducer;
import com.ptit.clone.service.DriverLocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverLocationService locationService;
    private final DriverEventProducer driverEventProducer;

    public DriverController(DriverLocationService locationService, DriverEventProducer driverEventProducer) {
        this.locationService = locationService;
        this.driverEventProducer = driverEventProducer;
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

    @PostMapping("/me/responses")
    public ResponseEntity<ApiResponse<Void>> respondBooking(
            @RequestHeader(value = "X-User-Id", required = false) Long driverIdHeader,
            @Valid @RequestBody DriverResponseRequest request
    ) {
        Long driverId = request.getDriverId() != null ? request.getDriverId() : driverIdHeader;
        if (driverId == null) {
            throw new AppException(HttpStatus.BAD_REQUEST, "driverId is required");
        }

        DriverResponseEvent.Decision decision;
        try {
            decision = DriverResponseEvent.Decision.valueOf(request.getStatus().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new AppException(HttpStatus.BAD_REQUEST, "status must be ACCEPTED or REJECTED");
        }

        driverEventProducer.publishDriverResponse(
                new DriverResponseEvent(request.getBookingId(), driverId, decision)
        );
        return ResponseEntity.ok(ApiResponse.ok("Driver response published", null));
    }
}
