package com.fundoo.notes.controller;

import com.fundoo.notes.service.EmailService;
import com.fundoo.notes.service.OtpService;
import com.fundoo.notes.service.RedisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

/**
 * REST controller exposing Redis key-value and email-backed OTP verification endpoints
 * under {@code /api/redis}.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/redis")
public class RedisController {

    private final RedisService redisService;
    private final OtpService otpService;
    private final EmailService emailService;

    public RedisController(
            RedisService redisService,
            OtpService otpService,
            EmailService emailService) {
        this.redisService = redisService;
        this.otpService = otpService;
        this.emailService = emailService;
    }

    @PostMapping("/save")
    public ResponseEntity<Map<String, String>> storeCacheEntry(
            @RequestParam("key") String cacheKey,
            @RequestParam("value") String cacheValue) {

        redisService.storeValue(cacheKey, cacheValue, Duration.ofMinutes(10));
        return ResponseEntity.ok(Map.of("message", "Data saved successfully"));
    }

    @GetMapping("/get/{key}")
    public ResponseEntity<Map<String, Object>> fetchCacheEntry(@PathVariable("key") String cacheKey) {
        Object cachedValue = redisService.retrieveValue(cacheKey);
        if (cachedValue == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("key", cacheKey, "value", cachedValue));
    }

    @DeleteMapping("/delete/{key}")
    public ResponseEntity<Map<String, String>> deleteCacheEntry(@PathVariable("key") String cacheKey) {
        redisService.removeKey(cacheKey);
        return ResponseEntity.ok(Map.of("message", "Data deleted successfully"));
    }

    @PostMapping("/otp/generate")
    public ResponseEntity<Map<String, String>> requestOtp(@RequestParam("email") String recipientEmail) {
        String generatedOtp = otpService.generateAndStoreOtp(recipientEmail);
        emailService.dispatchOtpEmail(recipientEmail, generatedOtp);

        return ResponseEntity.ok(Map.of(
                "message", "OTP sent successfully to registered email",
                "email", recipientEmail
        ));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<Map<String, String>> confirmOtp(
            @RequestParam("email") String recipientEmail,
            @RequestParam("otp") String submittedOtp) {

        boolean isOtpValid = otpService.validateAndConsumeOtp(recipientEmail, submittedOtp);
        if (!isOtpValid) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP"));
        }
        return ResponseEntity.ok(Map.of("message", "OTP verified successfully"));
    }
}
