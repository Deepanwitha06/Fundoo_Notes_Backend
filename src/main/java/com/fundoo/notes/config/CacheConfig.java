package com.fundoo.notes.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Enables Spring annotation-driven caching across service beans.
 *
 * @author Deepanwitha
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
