package com.payments.redis_demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentCacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    // --- Strings: transaction status ---

    public void setTransactionStatus(String txnId, String status) {
        redisTemplate.opsForValue().set("payment:txn:" + txnId, status);
    }

    public String getTransactionStatus(String txnId) {
        Object value = redisTemplate.opsForValue().get("payment:txn:" + txnId);
        return value != null ? value.toString() : null;
    }

    // --- Strings with TTL: OTP storage ---

    public void saveOtp(String userId, String otp) {
        redisTemplate.opsForValue().set(
                "otp:user:" + userId,
                otp,
                Duration.ofMinutes(5)
        );
    }

    public String getOtp(String userId) {
        Object value = redisTemplate.opsForValue().get("otp:user:" + userId);
        return value != null ? value.toString() : null;
    }

    // --- Lists: notification feed ---

    public void pushNotification(String userId, String message) {
        redisTemplate.opsForList().leftPush("notifications:user:" + userId, message);
        // keep only latest 100 notifications
        redisTemplate.opsForList().trim("notifications:user:" + userId, 0, 99);
    }

    public java.util.List<Object> getNotifications(String userId) {
        return redisTemplate.opsForList().range("notifications:user:" + userId, 0, 9);
    }

    // --- Hashes: session data ---

    public void saveSession(String token, Map<String, Object> sessionData) {
        redisTemplate.opsForHash().putAll("session:token:" + token, sessionData);
        redisTemplate.expire("session:token:" + token, Duration.ofMinutes(30));
    }

    public Map<Object, Object> getSession(String token) {
        return redisTemplate.opsForHash().entries("session:token:" + token);
    }

    public void deleteSession(String token) {
        redisTemplate.delete("session:token:" + token);
    }
}
