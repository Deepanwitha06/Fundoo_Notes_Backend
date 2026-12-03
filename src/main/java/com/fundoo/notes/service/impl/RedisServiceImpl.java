package com.fundoo.notes.service.impl;

import com.fundoo.notes.service.RedisService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Redis-backed implementation of {@link RedisService} delegating to {@link RedisTemplate}.
 *
 * @author Deepanwitha
 */
@Service
public class RedisServiceImpl implements RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void storeValue(String cacheKey, Object cacheValue, Duration timeToLive) {
        redisTemplate.opsForValue().set(cacheKey, cacheValue, timeToLive);
    }

    @Override
    public Object retrieveValue(String cacheKey) {
        return redisTemplate.opsForValue().get(cacheKey);
    }

    @Override
    public void removeKey(String cacheKey) {
        redisTemplate.delete(cacheKey);
    }

    @Override
    public boolean hasKey(String cacheKey) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(cacheKey));
    }

    @Override
    public void updateExpiration(String cacheKey, long expirationTimeout, TimeUnit timeUnit) {
        redisTemplate.expire(cacheKey, expirationTimeout, timeUnit);
    }
}
