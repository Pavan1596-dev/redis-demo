package com.payments.redis_demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final Duration TTL = Duration.ofHours(24);

    /**
     * Returns true if this is the FIRST time we've seen this requestId.
     * Returns false if it's a duplicate.
     */
    public boolean isFirstRequest(String requestId) {
        Boolean set = redisTemplate.opsForValue()
                .setIfAbsent("idempotency:" + requestId, "PROCESSED", TTL);
        return Boolean.TRUE.equals(set);
    }

    public boolean isDuplicate(String requestId) {
        return !isFirstRequest(requestId);
    }
}
