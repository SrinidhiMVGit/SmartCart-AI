package com.srinidhi.smartcart.ai.service;

import com.srinidhi.smartcart.ai.model.ParsedQueryIntent;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class SessionMemoryService {

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper ;

    public SessionMemoryService(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    //₹query cache for token and latency
    public Optional<ParsedQueryIntent> getCachedIntent(String normalizedQuery, String userAffinity) {
        String key = "qcache" + userAffinity + ":" + normalizedQuery.toLowerCase().trim();
        String json = redis.opsForValue().get(key);
        if(json == null) return Optional.empty();

        try {
            return Optional.of(mapper.readValue(json, ParsedQueryIntent.class));
        }
        catch (Exception ex) {
            return Optional.empty();
        }
    }

    public void cacheIntent(String normalizedQuery, String userAffinity, ParsedQueryIntent intent) {
        String key = "qcache" + userAffinity + ":"+ normalizedQuery.toLowerCase().trim();
        try {
            redis.opsForValue().set(key, mapper.writeValueAsString(intent), Duration.ofMinutes(30));
        }
        catch (Exception ignored) {}
    }

    //session memory for last 5 queries
    public void appendSessionHistory(String sessionId, String query) {
        String key = "Session:"+ sessionId;
        redis.opsForList().leftPush(key, query);
        redis.opsForList().trim(key, 0, 4);
        redis.expire(key, Duration.ofHours(2));
    }

    public List<String> getSessionHistory(String sessionId) {
        List<String> history = redis.opsForList().range("session:" + sessionId, 0, 4);
        return history != null ? history : List.of();
    }

    //real time user affinity by kafka consumer
    public String getUserAffinity(String userId) {
        String affinity = redis.opsForValue().get("affinity:" + userId);
        return affinity != null ? affinity : "GENERAL";
    }

    public void updateUserAffinity(String userId, String affinityTag) {
        redis.opsForValue().set("affinity:" + userId, affinityTag, Duration.ofMinutes(30));
    }

    //GDPR right to erasure
    public void purgeUserData(String userId) {
        redis.delete("affinity:" + userId);
    }
}
