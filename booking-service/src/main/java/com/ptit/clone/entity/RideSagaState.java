package com.ptit.clone.entity;

import com.ptit.clone.enums.SagaState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ride_saga_state")
@Getter
@Setter
@NoArgsConstructor
public class RideSagaState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false, unique = true)
    private Long bookingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "saga_state", nullable = false, length = 30)
    private SagaState sagaState = SagaState.STARTED;

    @Column(name = "fare_amount", precision = 12, scale = 2)
    private BigDecimal fareAmount;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "retry_count")
    private int retryCount = 0;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static RideSagaState init(Long bookingId) {
        RideSagaState state = new RideSagaState();
        state.bookingId = bookingId;
        state.sagaState = SagaState.STARTED;
        return state;
    }
}
