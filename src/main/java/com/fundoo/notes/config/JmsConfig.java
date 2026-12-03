package com.fundoo.notes.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;

/**
 * Enables Spring JMS listener infrastructure for consuming ActiveMQ queue events.
 *
 * @author Deepanwitha
 */
@Configuration
@EnableJms
public class JmsConfig {
}
