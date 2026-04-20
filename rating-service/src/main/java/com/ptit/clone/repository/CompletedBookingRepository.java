package com.ptit.clone.repository;

import com.ptit.clone.entity.CompletedBooking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompletedBookingRepository extends JpaRepository<CompletedBooking, Long> {
}
