package com.ptit.clone.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusRequest {

    @NotNull
    private Boolean online;

    private Double lat;
    private Double lng;
}
