package com.ptit.clone.service;

import com.ptit.clone.dto.DriverResponse;
import com.ptit.clone.dto.LoginRequest;
import com.ptit.clone.dto.RegisterRequest;
import com.ptit.clone.dto.kafka.DriverRegisteredEvent;
import com.ptit.clone.entity.Driver;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.kafka.producer.DriverEventProducer;
import com.ptit.clone.repository.DriverRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final DriverEventProducer driverEventProducer;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public DriverService(DriverRepository driverRepository,
                         PasswordEncoder passwordEncoder,
                         AuthenticationManager authenticationManager,
                         DriverEventProducer driverEventProducer) {
        this.driverRepository = driverRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.driverEventProducer = driverEventProducer;
    }

    @Transactional
    public DriverResponse register(RegisterRequest request) {
        String licenseNumber = resolveLicenseNumber(request);
        Driver.VehicleType vehicleType = resolveVehicleType(request.getVehicleType());

        if (driverRepository.existsByUsername(request.getUsername())) {
            throw new AppException(HttpStatus.CONFLICT, "Username already taken");
        }
        if (driverRepository.existsByEmail(request.getEmail())) {
            throw new AppException(HttpStatus.CONFLICT, "Email already in use");
        }
        if (driverRepository.existsByLicenseNumber(licenseNumber)) {
            throw new AppException(HttpStatus.CONFLICT, "License number already registered");
        }

        Driver driver = new Driver();
        driver.setUsername(request.getUsername());
        driver.setPassword(passwordEncoder.encode(request.getPassword()));
        driver.setEmail(request.getEmail());
        driver.setFullName(request.getFullName());
        driver.setPhoneNumber(request.getPhoneNumber());
        driver.setLicenseNumber(licenseNumber);
        driver.setVehicleType(vehicleType);

        Driver saved = driverRepository.save(driver);
        driverEventProducer.publishDriverRegistered(
                new DriverRegisteredEvent(saved.getId(), saved.getUsername(), saved.getEmail()));
        return DriverResponse.from(saved);
    }

    private String resolveLicenseNumber(RegisterRequest request) {
        String licenseNumber = request.getLicenseNumber();
        if (licenseNumber == null || licenseNumber.isBlank()) {
            licenseNumber = request.getLicensePlate();
        }
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "License number is required");
        }
        return licenseNumber.trim();
    }

    private Driver.VehicleType resolveVehicleType(String rawVehicleType) {
        if (rawVehicleType == null || rawVehicleType.isBlank()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Vehicle type is required");
        }
        String normalized = rawVehicleType.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "BIKE", "MOTORBIKE" -> Driver.VehicleType.MOTORBIKE;
            case "CAR" -> Driver.VehicleType.CAR;
            default -> throw new AppException(HttpStatus.BAD_REQUEST, "Vehicle type must be BIKE or CAR");
        };
    }

    @Transactional(readOnly = true)
    public DriverResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        Driver driver = driverRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        httpRequest.getSession().setAttribute("userId", driver.getId());
        httpRequest.getSession().setAttribute("username", driver.getUsername());
        httpRequest.getSession().setAttribute("role", "DRIVER");

        return DriverResponse.from(driver);
    }
}
