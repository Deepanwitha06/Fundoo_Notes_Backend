package com.fundoo.notes.event;

import java.time.LocalDateTime;

/**
 * Immutable domain event dispatched over RabbitMQ when a user schedules a note reminder.
 *
 * @author Deepanwitha
 */
public record ReminderEvent(
        Long userId,
        Long noteId,
        String email,
        String title,
        LocalDateTime reminderTime
) {
}
