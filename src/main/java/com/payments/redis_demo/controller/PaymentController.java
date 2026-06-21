package com.payments.redis_demo.controller;

import com.payments.redis_demo.service.IdempotencyService;
import com.payments.redis_demo.service.PaymentCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentCacheService cacheService;
    private final IdempotencyService idempotencyService;

    // Set transaction status
    @PostMapping("/txn/{txnId}/status")
    public ResponseEntity<String> setStatus(@PathVariable String txnId,
                                            @RequestParam String status) {
        cacheService.setTransactionStatus(txnId, status);
        return ResponseEntity.ok("Status set: " + status);
    }

    // Get transaction status
    @GetMapping("/txn/{txnId}/status")
    public ResponseEntity<String> getStatus(@PathVariable String txnId) {
        String status = cacheService.getTransactionStatus(txnId);
        if (status == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(status);
    }

    // Save OTP for a user
    @PostMapping("/otp/{userId}")
    public ResponseEntity<String> saveOtp(@PathVariable String userId,
                                          @RequestParam String otp) {
        cacheService.saveOtp(userId, otp);
        return ResponseEntity.ok("OTP saved with 5 minute expiry");
    }

    // Verify OTP
    @GetMapping("/otp/{userId}")
    public ResponseEntity<String> verifyOtp(@PathVariable String userId,
                                            @RequestParam String otp) {
        String stored = cacheService.getOtp(userId);
        if (stored == null) return ResponseEntity.status(410).body("OTP expired");
        if (!stored.equals(otp)) return ResponseEntity.status(401).body("Invalid OTP");
        return ResponseEntity.ok("OTP verified");
    }

    // Push notification
    @PostMapping("/notify/{userId}")
    public ResponseEntity<String> notify(@PathVariable String userId,
                                         @RequestParam String message) {
        cacheService.pushNotification(userId, message);
        return ResponseEntity.ok("Notification pushed");
    }

    // Get notifications
    @GetMapping("/notify/{userId}")
    public ResponseEntity<List<Object>> getNotifications(@PathVariable String userId) {
        return ResponseEntity.ok(cacheService.getNotifications(userId));
    }

    // Save session
    @PostMapping("/session/{token}")
    public ResponseEntity<String> saveSession(@PathVariable String token,
                                              @RequestBody Map<String, Object> data) {
        cacheService.saveSession(token, data);
        return ResponseEntity.ok("Session saved with 30 min expiry");
    }

    // Get session
    @GetMapping("/session/{token}")
    public ResponseEntity<Map<Object, Object>> getSession(@PathVariable String token) {
        Map<Object, Object> session = cacheService.getSession(token);
        if (session.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(session);
    }

    // Idempotent payment endpoint
    @PostMapping("/pay")
    public ResponseEntity<String> processPayment(@RequestHeader("X-Request-Id") String requestId,
                                                 @RequestParam String amount) {
        if (idempotencyService.isDuplicate(requestId)) {
            return ResponseEntity.status(200).body("Duplicate request — already processed");
        }
        // Simulate payment processing
        return ResponseEntity.ok("Payment of ₹" + amount + " processed. RequestId: " + requestId);
    }

    // Delete session (logout)
    @DeleteMapping("/session/{token}")
    public ResponseEntity<String> deleteSession(@PathVariable String token) {
        cacheService.deleteSession(token);
        return ResponseEntity.ok("Session deleted");
    }
}
