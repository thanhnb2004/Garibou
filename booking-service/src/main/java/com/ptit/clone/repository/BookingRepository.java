package com.ptit.clone.repository;

import com.ptit.clone.entity.Booking;
import com.ptit.clone.enums.BookingState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByDriverIdOrderByCreatedAtDesc(Long driverId);

    Optional<Booking> findByIdAndUserId(Long id, Long userId);

    boolean existsByDriverIdAndStatusIn(Long driverId, List<BookingState> statuses);
}
