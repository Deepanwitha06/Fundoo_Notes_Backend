package com.fundoo.notes.event;

/**
 * Immutable domain event published over JMS whenever a new user registers.
 *
 * @author Deepanwitha
 */
public record UserRegistrationEvent(
        Long userId,
        String firstName,
        String email
) {
}
