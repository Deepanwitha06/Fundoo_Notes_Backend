package com.fundoo.notes.service;

import com.fundoo.notes.event.UserRegistrationEvent;

/**
 * Event publisher contract for dispatching user registration notifications asynchronously.
 *
 * @author Deepanwitha
 */
public interface UserRegistrationEventPublisher {

    /**
     * Publishes a user registration event to the configured messaging channel.
     *
     * @param registrationEvent event payload describing the newly registered user
     */
    void publishRegistrationEvent(UserRegistrationEvent registrationEvent);
}
