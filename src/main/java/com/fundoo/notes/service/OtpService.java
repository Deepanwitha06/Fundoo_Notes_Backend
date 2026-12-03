package com.fundoo.notes.service;

/**
 * Service contract for generating and verifying short-lived one-time passcodes (OTPs).
 *
 * @author Deepanwitha
 */
public interface OtpService {

    /**
     * Generates a 6-digit numeric OTP and persists it with a configured TTL.
     *
     * @param recipientEmail target user email address
     * @return generated 6-digit OTP string
     */
    String generateAndStoreOtp(String recipientEmail);

    /**
     * Validates a submitted OTP against the stored value and consumes it upon match.
     *
     * @param recipientEmail target user email address
     * @param submittedOtp   OTP code provided by the user
     * @return {@code true} if valid and consumed; {@code false} otherwise
     */
    boolean validateAndConsumeOtp(String recipientEmail, String submittedOtp);
}
