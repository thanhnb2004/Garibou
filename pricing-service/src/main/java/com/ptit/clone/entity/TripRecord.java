package com.ptit.clone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * TimescaleDB hypertable — được tạo và ghi bởi tracking-service.
 * Pricing-service chỉ READ để tính cước thực tế.
 *
 * DDL (chạy một lần khi setup TimescaleDB):
 *   CREATE TABLE trip_records (
 *     id          BIGSERIAL,
 *     booking_id  BIGINT       NOT NULL,
 *     lat         DOUBLE PRECISION NOT NULL,
 *     lng         DOUBLE PRECISION NOT NULL,
 *     recorded_at TIMESTAMPTZ  NOT NULL,
 *     PRIMARY KEY (id, recorded_at)
 *   );
 *   SELECT create_hypertable('trip_records', 'recorded_at');
 *   CREATE INDEX ON trip_records (booking_id, recorded_at DESC);
 */
@Entity
@Table(name = "trip_records")
@Getter
@Setter
@NoArgsConstructor
public class TripRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}
