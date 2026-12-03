package com.fundoo.notes.service.impl;

import com.fundoo.notes.event.ReminderEvent;
import com.fundoo.notes.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ AMQP listener consuming reminder events and dispatching notification emails.
 *
 * @author Deepanwitha
 */
@Component
public class RabbitMQReminderConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQReminderConsumer.class);

    private final EmailService emailService;

    public RabbitMQReminderConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = "${app.rabbitmq.reminder-queue}")
    public void handleReminderEvent(ReminderEvent reminderEvent) {
        LOGGER.info(
                "Reminder event received. User ID: {}, Note ID: {}, Email: {}, Reminder Time: {}",
                reminderEvent.userId(),
                reminderEvent.noteId(),
                reminderEvent.email(),
                reminderEvent.reminderTime()
        );

        if (reminderEvent.email() != null && !reminderEvent.email().isBlank()) {
            emailService.dispatchReminderEmail(
                    reminderEvent.email(),
                    reminderEvent.title(),
                    reminderEvent.reminderTime()
            );
        }
    }
}
