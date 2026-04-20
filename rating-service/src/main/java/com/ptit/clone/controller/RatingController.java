package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.DriverRatingSummary;
import com.ptit.clone.dto.RatingRequest;
import com.ptit.clone.entity.Rating;
import com.ptit.clone.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ApiResponse<Rating> rate(@RequestHeader("X-User-Id") Long userId,
                                    @Valid @RequestBody RatingRequest request) {
        return ApiResponse.ok("Đã đánh giá", ratingService.rate(request, userId));
    }

    @GetMapping("/driver/{driverId}")
    public ApiResponse<DriverRatingSummary> driverSummary(@PathVariable Long driverId) {
        return ApiResponse.ok(ratingService.getDriverSummary(driverId));
    }
}
