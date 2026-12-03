package com.fundoo.notes.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Aspect providing centralized entry and exit logging for all service-layer invocations.
 *
 * @author Deepanwitha
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.fundoo.notes.service..*(..))")
    public void logMethodEntry(JoinPoint serviceJoinPoint) {
        LOGGER.info("Executing service method: {}", serviceJoinPoint.getSignature().toShortString());
    }

    @After("execution(* com.fundoo.notes.service..*(..))")
    public void logMethodExit(JoinPoint serviceJoinPoint) {
        LOGGER.info("Completed service method: {}", serviceJoinPoint.getSignature().toShortString());
    }
}
