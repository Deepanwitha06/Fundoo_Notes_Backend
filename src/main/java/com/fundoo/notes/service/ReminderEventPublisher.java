package com.fundoo.notes.service;

import com.fundoo.notes.event.ReminderEvent;

/**
 * Event publisher contract for dispatching scheduled note reminder events.
 *
 * @author Deepanwitha
 */
public interface ReminderEventPublisher {

    /**
     * Publishes a reminder event to the configured AMQP exchange.
     *
     * @param reminderEvent event payload containing recipient and note reminder details
     */
    void publishReminderEvent(ReminderEvent reminderEvent);
}
