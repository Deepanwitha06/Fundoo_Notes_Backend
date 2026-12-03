package com.fundoo.notes.service.impl;

import com.fundoo.notes.service.OtpService;
import com.fundoo.notes.service.RedisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

/**
 * Redis-backed {@link OtpService} generating cryptographically random 6-digit OTPs.
 *
 * @author Deepanwitha
 */
@Service
public class OtpServiceImpl implements OtpService {

    private static final String OTP_KEY_PREFIX = "OTP:";

    private final RedisService redisService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.redis.otp-expiration}")
    private long otpValiditySeconds;

    public OtpServiceImpl(RedisService redisService) {
        this.redisService = redisService;
    }

    @Override
    public String generateAndStoreOtp(String recipientEmail) {
        String generatedOtp = String.format("%06d", secureRandom.nextInt(1_000_000));
        redisService.storeValue(
                buildOtpRedisKey(recipientEmail),
                generatedOtp,
                Duration.ofSeconds(otpValiditySeconds)
        );
        return generatedOtp;
    }

    @Override
    public boolean validateAndConsumeOtp(String recipientEmail, String submittedOtp) {
        String redisOtpKey = buildOtpRedisKey(recipientEmail);
        Object cachedOtp = redisService.retrieveValue(redisOtpKey);

        if (cachedOtp == null || !cachedOtp.toString().equals(submittedOtp)) {
            return false;
        }

        // Single-use enforcement: delete OTP immediately after successful verification.
        redisService.removeKey(redisOtpKey);
        return true;
    }

    private String buildOtpRedisKey(String recipientEmail) {
        return OTP_KEY_PREFIX + recipientEmail;
    }
}
