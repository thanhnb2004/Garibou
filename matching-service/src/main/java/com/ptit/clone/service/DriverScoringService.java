package com.ptit.clone.service;

import com.ptit.clone.model.DriverCandidate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Tính điểm ưu tiên cho từng tài xế theo công thức:
 *
 *   Score = 0.5 × (1 / distance_km)
 *         + 0.3 × (rating / 5)
 *         + 0.2 × acceptance_rate
 *
 * Trọng số:
 *   - 0.5 khoảng cách: tài xế gần được ưu tiên cao nhất
 *   - 0.3 rating:      tài xế có rating tốt được ưu tiên hơn
 *   - 0.2 acceptance:  tài xế hay chấp nhận ít từ chối hơn
 */
@Service
public class DriverScoringService {

    private static final double W_DISTANCE   = 0.5;
    private static final double W_RATING     = 0.3;
    private static final double W_ACCEPTANCE = 0.2;

    /**
     * Tính điểm và sắp xếp giảm dần (điểm cao nhất đứng đầu).
     */
    public List<DriverCandidate> scoreAndSort(List<DriverCandidate> candidates) {
        candidates.forEach(this::computeScore);
        candidates.sort(Comparator.comparingDouble(DriverCandidate::getScore).reversed());
        return candidates;
    }

    private void computeScore(DriverCandidate c) {
        double distanceScore   = (c.getDistanceKm() > 0) ? (1.0 / c.getDistanceKm()) : 1.0;
        double ratingScore     = c.getRating() / 5.0;
        double acceptanceScore = c.getAcceptanceRate();

        double score = W_DISTANCE   * distanceScore
                     + W_RATING     * ratingScore
                     + W_ACCEPTANCE * acceptanceScore;

        c.setScore(score);
    }
}
