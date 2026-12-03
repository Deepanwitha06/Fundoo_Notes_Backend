package com.fundoo.notes.service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Service contract for key-value caching and expiration management in Redis.
 *
 * @author Deepanwitha
 */
public interface RedisService {

    void storeValue(String cacheKey, Object cacheValue, Duration timeToLive);

    Object retrieveValue(String cacheKey);

    void removeKey(String cacheKey);

    boolean hasKey(String cacheKey);

    void updateExpiration(String cacheKey, long expirationTimeout, TimeUnit timeUnit);
}
