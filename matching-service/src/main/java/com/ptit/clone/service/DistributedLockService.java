package com.ptit.clone.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Distributed lock dùng Redis SET NX EX.
 *
 * Key: lock:matching:driver:{driverId}
 * Value: bookingId (để biết lock này thuộc booking nào)
 * TTL: 35 giây (driver có 30s phản hồi + 5s buffer)
 */
@Service
public class DistributedLockService {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockService.class);
    private static final String LOCK_PREFIX = "lock:matching:driver:";

    private final RedisTemplate<String, String> redisTemplate;

    public DistributedLockService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Thử đặt lock cho tài xế.
     * Dùng SET NX EX — atomic, không xảy ra race condition.
     *
     * @return true nếu lock thành công (tài xế chưa bị ghép bởi instance khác)
     */
    public boolean tryLock(Long driverId, Long bookingId, int ttlSeconds) {
        String key   = LOCK_PREFIX + driverId;
        String value = String.valueOf(bookingId);

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(key, value, Duration.ofSeconds(ttlSeconds));

        boolean success = Boolean.TRUE.equals(acquired);
        if (success) {
            log.debug("Lock acquired for driver [{}] booking [{}] TTL={}s", driverId, bookingId, ttlSeconds);
        } else {
            log.debug("Lock FAILED for driver [{}] — already locked by another booking", driverId);
        }
        return success;
    }

    /**
     * Giải phóng lock sau khi driver từ chối hoặc timeout.
     * Chỉ xóa nếu value vẫn là bookingId của mình (tránh xóa nhầm lock mới).
     */
    public void releaseLock(Long driverId, Long bookingId) {
        String key      = LOCK_PREFIX + driverId;
        String expected = String.valueOf(bookingId);
        String current  = redisTemplate.opsForValue().get(key);

        if (expected.equals(current)) {
            redisTemplate.delete(key);
            log.debug("Lock released for driver [{}] booking [{}]", driverId, bookingId);
        } else {
            log.debug("Lock for driver [{}] already expired or owned by another booking, skip release", driverId);
        }
    }

    public boolean isLocked(Long driverId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(LOCK_PREFIX + driverId));
    }
}
