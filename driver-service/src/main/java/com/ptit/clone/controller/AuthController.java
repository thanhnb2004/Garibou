package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.DriverResponse;
import com.ptit.clone.dto.LoginRequest;
import com.ptit.clone.dto.RegisterRequest;
import com.ptit.clone.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final DriverService driverService;

    public AuthController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<DriverResponse>> register(@Valid @RequestBody RegisterRequest request) {
        DriverResponse driver = driverService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Driver registered successfully", driver));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<DriverResponse>> login(@Valid @RequestBody LoginRequest request) {
        DriverResponse driver = driverService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", driver));
    }
}
