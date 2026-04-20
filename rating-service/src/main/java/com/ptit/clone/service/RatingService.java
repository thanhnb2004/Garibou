package com.ptit.clone.service;

import com.ptit.clone.dto.DriverRatingSummary;
import com.ptit.clone.dto.RatingRequest;
import com.ptit.clone.entity.CompletedBooking;
import com.ptit.clone.entity.Rating;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.repository.CompletedBookingRepository;
import com.ptit.clone.repository.RatingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final CompletedBookingRepository completedBookingRepository;

    public RatingService(RatingRepository ratingRepository,
                         CompletedBookingRepository completedBookingRepository) {
        this.ratingRepository = ratingRepository;
        this.completedBookingRepository = completedBookingRepository;
    }

    @Transactional
    public void saveCompletedBooking(Long bookingId, Long userId, Long driverId,
                                     java.math.BigDecimal fare) {
        CompletedBooking cb = completedBookingRepository.findById(bookingId)
                .orElseGet(CompletedBooking::new);
        cb.setBookingId(bookingId);
        cb.setUserId(userId);
        cb.setDriverId(driverId);
        cb.setFare(fare);
        completedBookingRepository.save(cb);
    }

    @Transactional
    public Rating rate(RatingRequest request, Long userId) {
        CompletedBooking cb = completedBookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new AppException(HttpStatus.BAD_REQUEST,
                        "Chuyến chưa hoàn tất hoặc không tồn tại"));
        if (!cb.getUserId().equals(userId)) {
            throw new AppException(HttpStatus.FORBIDDEN, "Không phải chuyến của bạn");
        }
        if (ratingRepository.findByBookingId(request.getBookingId()).isPresent()) {
            throw new AppException(HttpStatus.CONFLICT, "Chuyến đã được đánh giá");
        }
        Rating r = new Rating();
        r.setBookingId(request.getBookingId());
        r.setUserId(userId);
        r.setDriverId(cb.getDriverId());
        r.setStars(request.getStars());
        r.setComment(request.getComment());
        return ratingRepository.save(r);
    }

    public DriverRatingSummary getDriverSummary(Long driverId) {
        Double avg = ratingRepository.averageByDriver(driverId);
        return new DriverRatingSummary(driverId, avg == null ? 0 : avg,
                ratingRepository.findTop10ByDriverIdOrderByCreatedAtDesc(driverId));
    }
}
