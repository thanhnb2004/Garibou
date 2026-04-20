package com.ptit.clone.dto;

import com.ptit.clone.entity.Rating;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DriverRatingSummary {
    private Long driverId;
    private Double averageStars;
    private List<Rating> recent;
}
