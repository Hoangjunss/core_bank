
---
name: create-idempotency-key
description: Implement idempotency handling using Redis
version: 1.0
---

# Skill: Implement Idempotency Key

## Steps
1. Add `spring-boot-starter-data-redis` dependency.
2. Create `IdempotencyService` in `infrastructure` (or as a shared component).
3. The service provides a `process(key, supplier)` method that checks Redis cache before executing the supplier.

## Example
```java
@Service
public class IdempotencyService {
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> T process(String key, Supplier<T> supplier) {
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, new TypeReference<T>() {});
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize cached result", e);
            }
        }
        T result = supplier.get();
        try {
            String json = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(key, json, Duration.ofHours(24));
        } catch (Exception e) {
            throw new RuntimeException("Failed to cache result", e);
        }
        return result;
    }
}