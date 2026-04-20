package com.ptit.clone.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestedEvent {

    private Long bookingId;
    private Long userId;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private String pickupAddress;
    private String dropoffAddress;
    // vehicleType không có trong booking-service event nên matching mặc định tìm cả hai loại
    // hoặc booking-service có thể thêm field này sau
    private String vehicleType; // MOTORBIKE | CAR | null (tìm tất cả)
}
