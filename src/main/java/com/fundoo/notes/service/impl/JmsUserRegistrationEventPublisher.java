package com.fundoo.notes.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundoo.notes.event.UserRegistrationEvent;
import com.fundoo.notes.service.UserRegistrationEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * ActiveMQ / JMS implementation of {@link UserRegistrationEventPublisher}
 * that serializes registration events as JSON payloads.
 *
 * @author Deepanwitha
 */
@Service
public class JmsUserRegistrationEventPublisher implements UserRegistrationEventPublisher {

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String registrationQueueName;

    public JmsUserRegistrationEventPublisher(
            JmsTemplate jmsTemplate,
            ObjectMapper objectMapper,
            @Value("${app.jms.user-registration-queue}") String registrationQueueName) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.registrationQueueName = registrationQueueName;
    }

    @Override
    public void publishRegistrationEvent(UserRegistrationEvent registrationEvent) {
        try {
            String serializedPayload = objectMapper.writeValueAsString(registrationEvent);
            jmsTemplate.convertAndSend(registrationQueueName, serializedPayload);
        } catch (JsonProcessingException serializationException) {
            throw new IllegalStateException(
                    "Unable to serialize user registration event",
                    serializationException
            );
        }
    }
}
