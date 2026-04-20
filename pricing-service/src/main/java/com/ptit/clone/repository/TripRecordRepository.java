package com.ptit.clone.repository;

import com.ptit.clone.entity.TripRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TripRecordRepository extends JpaRepository<TripRecord, Long> {

    /**
     * Lấy tất cả GPS points của booking, sắp xếp theo thời gian.
     * Pricing dùng để tính tổng quãng đường thực tế bằng Haversine liên tiếp.
     */
    List<TripRecord> findByBookingIdOrderByRecordedAtAsc(Long bookingId);

    /**
     * Tính thời gian chuyến đi (phút) bằng SQL — để database xử lý hiệu quả hơn.
     * EXTRACT(EPOCH ...) trả về số giây, chia 60 = phút.
     */
    @Query(value = """
            SELECT EXTRACT(EPOCH FROM (MAX(recorded_at) - MIN(recorded_at))) / 60.0
            FROM trip_records
            WHERE booking_id = :bookingId
            """, nativeQuery = true)
    Optional<Double> findDurationMinutesByBookingId(@Param("bookingId") Long bookingId);

    boolean existsByBookingId(Long bookingId);
}
