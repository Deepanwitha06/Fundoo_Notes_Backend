package com.fundoo.notes.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundoo.notes.event.UserRegistrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * ActiveMQ JMS listener consuming user registration events from the configured queue.
 *
 * @author Deepanwitha
 */
@Component
public class UserRegistrationEventConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserRegistrationEventConsumer.class);

    private final ObjectMapper objectMapper;

    public UserRegistrationEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = "${app.jms.user-registration-queue}")
    public void handleRegistrationEvent(String serializedPayload) {
        try {
            UserRegistrationEvent registrationEvent =
                    objectMapper.readValue(serializedPayload, UserRegistrationEvent.class);

            LOGGER.info(
                    "Registration event received. User ID: {}, Email: {}",
                    registrationEvent.userId(),
                    registrationEvent.email()
            );
        } catch (Exception processingException) {
            LOGGER.error("Failed to process user registration event", processingException);
            throw new IllegalStateException("Unable to process registration event", processingException);
        }
    }
}
