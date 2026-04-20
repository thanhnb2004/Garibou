package com.ptit.clone.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationRequest {

    @NotNull
    private Double lat;

    @NotNull
    private Double lng;
}
