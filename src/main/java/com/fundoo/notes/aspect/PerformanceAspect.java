package com.fundoo.notes.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Aspect measuring and logging execution latency across all service-layer methods.
 *
 * @author Deepanwitha
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(PerformanceAspect.class);

    @Around("execution(* com.fundoo.notes.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startTimestampMillis = System.currentTimeMillis();

        try {
            return proceedingJoinPoint.proceed();
        } finally {
            long elapsedMillis = System.currentTimeMillis() - startTimestampMillis;
            LOGGER.info(
                    "Method: {} | Execution Time: {} ms",
                    proceedingJoinPoint.getSignature().toShortString(),
                    elapsedMillis
            );
        }
    }
}
