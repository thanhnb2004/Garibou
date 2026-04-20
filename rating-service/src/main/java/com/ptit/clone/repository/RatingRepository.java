package com.ptit.clone.repository;

import com.ptit.clone.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByBookingId(Long bookingId);

    List<Rating> findTop10ByDriverIdOrderByCreatedAtDesc(Long driverId);

    @Query("select avg(r.stars) from Rating r where r.driverId = :driverId")
    Double averageByDriver(Long driverId);
}
