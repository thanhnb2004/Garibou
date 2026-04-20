package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.BookingResponse;
import com.ptit.clone.dto.CreateBookingRequest;
import com.ptit.clone.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // ── Create ──────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> create(
            @RequestHeader(value = "X-User-Id", required = false) Long userIdHeader,
            @Valid @RequestBody CreateBookingRequest request) {
        if (userIdHeader != null) {
            request.setUserId(userIdHeader);
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Booking created", bookingService.createBooking(request)));
    }

    // ── Query ────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("OK", bookingService.getBooking(id)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("OK", bookingService.getBookingsByUser(userId)));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(ApiResponse.ok("OK", bookingService.getBookingsByDriver(driverId)));
    }

    // ── Driver-triggered transitions ─────────────────────────────────────────

    @PatchMapping("/{id}/driver-arrived")
    public ResponseEntity<ApiResponse<BookingResponse>> driverArrived(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Driver arrived", bookingService.markDriverArrived(id)));
    }

    @PatchMapping("/{id}/pickup")
    public ResponseEntity<ApiResponse<BookingResponse>> pickup(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Passenger picked up", bookingService.markPassengerPickedUp(id)));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<ApiResponse<BookingResponse>> startTrip(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Trip started", bookingService.startTrip(id)));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<BookingResponse>> completeTrip(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Trip completed", bookingService.completeTrip(id)));
    }

    // ── Cancel ──────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancel(@PathVariable Long id,
                                                               @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.getOrDefault("reason", "Cancelled by user") : "Cancelled by user";
        return ResponseEntity.ok(ApiResponse.ok("Booking cancelled", bookingService.cancelBooking(id, reason)));
    }
}
