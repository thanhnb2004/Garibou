package com.ptit.clone.service;

import com.ptit.clone.config.PricingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Đọc surge multiplier từ Redis cache.
 *
 * Key:   surge:{gridId}    (được Analytics Service cập nhật, TTL 60s)
 * Value: decimal string    ví dụ "1.5", "2.0"
 *
 * Nếu key không tồn tại (cache miss) → fallback về default-multiplier từ config.
 */
@Service
public class SurgeService {

    private static final Logger log = LoggerFactory.getLogger(SurgeService.class);

    private final RedisTemplate<String, String> redisTemplate;
    private final GridService gridService;
    private final PricingProperties pricingProperties;

    public SurgeService(RedisTemplate<String, String> redisTemplate,
                        GridService gridService,
                        PricingProperties pricingProperties) {
        this.redisTemplate    = redisTemplate;
        this.gridService      = gridService;
        this.pricingProperties = pricingProperties;
    }

    /**
     * Lấy surge multiplier cho vị trí pickup.
     * TTL của key được quản lý bởi Analytics Service, không set ở đây.
     */
    public BigDecimal getSurgeMultiplier(double pickupLat, double pickupLng) {
        String key = gridService.surgeKey(pickupLat, pickupLng);
        try {
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                BigDecimal multiplier = new BigDecimal(value);
                log.debug("Surge cache hit key=[{}] multiplier=[{}]", key, multiplier);
                return multiplier;
            }
        } catch (Exception e) {
            log.warn("Failed to read surge cache key=[{}]: {}", key, e.getMessage());
        }

        BigDecimal defaultMultiplier = pricingProperties.getSurge().getDefaultMultiplier();
        log.debug("Surge cache miss key=[{}], using default=[{}]", key, defaultMultiplier);
        return defaultMultiplier;
    }

    public String getGridId(double pickupLat, double pickupLng) {
        return gridService.computeGridId(pickupLat, pickupLng);
    }
}
