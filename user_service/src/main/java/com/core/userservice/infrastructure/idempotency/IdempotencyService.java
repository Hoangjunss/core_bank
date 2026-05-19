package com.core.userservice.infrastructure.idempotency;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Redis-backed idempotency service.
 * If the same key has already been processed, returns the cached result.
 */
@Service
public class IdempotencyService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate,
                              ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper  = objectMapper;
    }

    public <T> T process(String key, Supplier<T> supplier) {
        String redisKey = "idempotency:" + key;
        String cached   = redisTemplate.opsForValue().get(redisKey);

        if (cached != null) {
            try {
                return objectMapper.readValue(cached, new TypeReference<T>() {});
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize cached idempotency result", e);
            }
        }

        T result = supplier.get();

        try {
            String json = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(redisKey, json, Duration.ofHours(24));
        } catch (Exception e) {
            throw new RuntimeException("Failed to cache idempotency result", e);
        }

        return result;
    }
}
