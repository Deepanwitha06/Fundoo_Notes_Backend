package com.fundoo.notes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Configures {@link RedisTemplate} with string key serialization
 * and JSON value serialization for structured Redis operations.
 *
 * @author Deepanwitha
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);

        StringRedisSerializer keyStringSerializer = new StringRedisSerializer();
        GenericJacksonJsonRedisSerializer valueJsonSerializer =
                new GenericJacksonJsonRedisSerializer(
                        tools.jackson.databind.json.JsonMapper.builder().build()
                );

        redisTemplate.setKeySerializer(keyStringSerializer);
        redisTemplate.setHashKeySerializer(keyStringSerializer);
        redisTemplate.setValueSerializer(valueJsonSerializer);
        redisTemplate.setHashValueSerializer(valueJsonSerializer);

        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }
}
