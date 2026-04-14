package com.ptit.clone.repository;

import com.ptit.clone.entity.RideSagaState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RideSagaStateRepository extends JpaRepository<RideSagaState, Long> {

    Optional<RideSagaState> findByBookingId(Long bookingId);
}
