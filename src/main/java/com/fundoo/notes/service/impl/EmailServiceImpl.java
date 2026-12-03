package com.fundoo.notes.service.impl;

import com.fundoo.notes.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * {@link JavaMailSender}-backed implementation of {@link EmailService} dispatching
 * OTP and reminder notification emails via configured SMTP.
 *
 * @author Deepanwitha
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final DateTimeFormatter REMINDER_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderAddress;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void dispatchOtpEmail(String recipientEmail, String otpCode) {
        try {
            SimpleMailMessage mailMessage = createBaseMailMessage(
                    recipientEmail,
                    "Fundoo Notes - Password Reset OTP"
            );
            mailMessage.setText(
                    "Hello,\n\n"
                    + "Your One-Time Password (OTP) for resetting your Fundoo Notes account password is:\n\n"
                    + "  " + otpCode + "\n\n"
                    + "This OTP is valid for 5 minutes. If you did not request this, please ignore this email.\n\n"
                    + "Best regards,\n"
                    + "Fundoo Notes Team"
            );

            mailSender.send(mailMessage);
            LOGGER.info("Password reset OTP email dispatched to: {}", recipientEmail);
        } catch (Exception mailException) {
            LOGGER.error("Failed to send OTP email to {}: {}", recipientEmail, mailException.getMessage());
        }
    }

    @Override
    public void dispatchReminderEmail(
            String recipientEmail,
            String noteTitle,
            LocalDateTime scheduledReminderTime) {

        try {
            SimpleMailMessage mailMessage = createBaseMailMessage(
                    recipientEmail,
                    "Fundoo Notes Reminder: " + noteTitle
            );

            String formattedSchedule = scheduledReminderTime != null
                    ? scheduledReminderTime.format(REMINDER_TIME_FORMATTER)
                    : "Scheduled Time";

            mailMessage.setText(
                    "Hello,\n\n"
                    + "This is your scheduled Fundoo Notes reminder for:\n\n"
                    + "  Note Title: " + noteTitle + "\n"
                    + "  Scheduled Time: " + formattedSchedule + "\n\n"
                    + "Best regards,\n"
                    + "Fundoo Notes Team"
            );

            mailSender.send(mailMessage);
            LOGGER.info("Reminder email dispatched to: {}", recipientEmail);
        } catch (Exception mailException) {
            LOGGER.error("Failed to send reminder email to {}: {}", recipientEmail, mailException.getMessage());
        }
    }

    private SimpleMailMessage createBaseMailMessage(String recipientEmail, String emailSubject) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        if (senderAddress != null && !senderAddress.isBlank()) {
            mailMessage.setFrom(senderAddress);
        }
        mailMessage.setTo(recipientEmail);
        mailMessage.setSubject(emailSubject);
        return mailMessage;
    }
}
