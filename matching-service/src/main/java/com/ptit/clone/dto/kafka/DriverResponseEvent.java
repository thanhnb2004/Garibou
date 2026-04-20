package com.ptit.clone.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DriverResponseEvent {

    public enum Decision { ACCEPTED, REJECTED }

    private Long bookingId;
    private Long driverId;
    private Decision decision;
}
