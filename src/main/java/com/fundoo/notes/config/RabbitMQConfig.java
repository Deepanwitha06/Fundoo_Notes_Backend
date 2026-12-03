package com.fundoo.notes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures RabbitMQ direct exchange, durable reminder queue, routing binding,
 * and JSON message serialization.
 *
 * @author Deepanwitha
 */
@Configuration
@EnableRabbit
public class RabbitMQConfig {

    @Value("${app.rabbitmq.reminder-queue}")
    private String reminderQueueName;

    @Value("${app.rabbitmq.reminder-exchange}")
    private String reminderExchangeName;

    @Value("${app.rabbitmq.reminder-routing-key}")
    private String reminderRoutingKey;

    @Bean
    public Queue reminderQueue() {
        return QueueBuilder.durable(reminderQueueName).build();
    }

    @Bean
    public DirectExchange reminderExchange() {
        return new DirectExchange(reminderExchangeName);
    }

    @Bean
    public Binding reminderBinding() {
        return BindingBuilder.bind(reminderQueue())
                .to(reminderExchange())
                .with(reminderRoutingKey);
    }

    @Bean
    public MessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            @Value("${spring.rabbitmq.listener.simple.auto-startup:true}") boolean autoStartup) {

        SimpleRabbitListenerContainerFactory listenerContainerFactory =
                new SimpleRabbitListenerContainerFactory();
        listenerContainerFactory.setConnectionFactory(connectionFactory);
        listenerContainerFactory.setMessageConverter(messageConverter);
        listenerContainerFactory.setAutoStartup(autoStartup);
        return listenerContainerFactory;
    }
}
