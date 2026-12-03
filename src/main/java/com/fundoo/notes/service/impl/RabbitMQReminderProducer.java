package com.fundoo.notes.service.impl;

import com.fundoo.notes.event.ReminderEvent;
import com.fundoo.notes.service.ReminderEventPublisher;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * RabbitMQ AMQP producer publishing {@link ReminderEvent} messages to the reminder exchange.
 *
 * @author Deepanwitha
 */
@Service
public class RabbitMQReminderProducer implements ReminderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String reminderExchangeName;
    private final String reminderRoutingKey;

    public RabbitMQReminderProducer(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.reminder-exchange}") String reminderExchangeName,
            @Value("${app.rabbitmq.reminder-routing-key}") String reminderRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.reminderExchangeName = reminderExchangeName;
        this.reminderRoutingKey = reminderRoutingKey;
    }

    @Override
    public void publishReminderEvent(ReminderEvent reminderEvent) {
        rabbitTemplate.convertAndSend(reminderExchangeName, reminderRoutingKey, reminderEvent);
    }
}
