package com.fundoo.notes.service;

import java.time.LocalDateTime;

/**
 * Service contract for dispatching transactional notification emails.
 *
 * @author Deepanwitha
 */
public interface EmailService {

    /**
     * Sends a one-time passcode email for password reset verification.
     *
     * @param recipientEmail target email address
     * @param otpCode        6-digit verification code
     */
    void dispatchOtpEmail(String recipientEmail, String otpCode);

    /**
     * Sends a scheduled note reminder notification email.
     *
     * @param recipientEmail        target email address
     * @param noteTitle             title of the note with the reminder
     * @param scheduledReminderTime scheduled reminder date and time
     */
    void dispatchReminderEmail(String recipientEmail, String noteTitle, LocalDateTime scheduledReminderTime);
}
