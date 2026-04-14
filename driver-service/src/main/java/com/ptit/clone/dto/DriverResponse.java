package com.ptit.clone.dto;

import com.ptit.clone.entity.Driver;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DriverResponse {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String licenseNumber;
    private Driver.VehicleType vehicleType;
    private Driver.Status status;
    private LocalDateTime createdAt;

    public static DriverResponse from(Driver driver) {
        DriverResponse response = new DriverResponse();
        response.id = driver.getId();
        response.username = driver.getUsername();
        response.email = driver.getEmail();
        response.fullName = driver.getFullName();
        response.phoneNumber = driver.getPhoneNumber();
        response.licenseNumber = driver.getLicenseNumber();
        response.vehicleType = driver.getVehicleType();
        response.status = driver.getStatus();
        response.createdAt = driver.getCreatedAt();
        return response;
    }
}
