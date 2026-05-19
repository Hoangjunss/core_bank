package com.core.accountservice.infrastructure.idempotency;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate,
                              ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper  = objectMapper;
    }

    public <T> T process(String key, Class<T> responseType, Supplier<T> supplier) {
        String redisKey = "idempotency:" + key;
        
        String cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            if ("PROCESSING".equals(cached)) {
                throw new RuntimeException("Request is currently being processed");
            }
            try {
                return objectMapper.readValue(cached, responseType);
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize cached idempotency result", e);
            }
        }

        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(redisKey, "PROCESSING", Duration.ofMinutes(1));
        if (Boolean.FALSE.equals(acquired)) {
            throw new RuntimeException("Request is currently being processed or already completed");
        }

        try {
            T result = supplier.get();
            String json = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(redisKey, json, Duration.ofHours(24));
            return result;
        } catch (Exception e) {
            redisTemplate.delete(redisKey);
            throw e;
        }
    }
}
