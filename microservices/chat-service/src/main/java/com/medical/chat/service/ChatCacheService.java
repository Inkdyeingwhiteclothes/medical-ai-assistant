package com.medical.chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.medical.chat.dto.ChatSessionMessagesCacheValue;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatCacheService {

    static final String USER_SESSIONS_KEY_PREFIX = "chat:sessions:user:";
    static final String SESSION_MESSAGES_KEY_PREFIX = "chat:messages:session:";
    static final long USER_SESSIONS_TTL_MINUTES = 15;
    static final long SESSION_MESSAGES_TTL_MINUTES = 30;
    static final int MAX_CACHED_MESSAGES = 50;

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = createCacheObjectMapper();

    public Optional<List<ChatSession>> getUserSessions(Long userId) {
        Object cached = readValue(buildUserSessionsKey(userId));
        if (cached == null) {
            return Optional.empty();
        }

        List<ChatSession> sessions = convertList(cached, ChatSession.class);
        return sessions == null ? Optional.empty() : Optional.of(sessions);
    }

    public void cacheUserSessions(Long userId, List<ChatSession> sessions) {
        writeValue(buildUserSessionsKey(userId), sessions, USER_SESSIONS_TTL_MINUTES);
    }

    public void evictUserSessions(Long userId) {
        if (userId != null) {
            redisTemplate.delete(buildUserSessionsKey(userId));
        }
    }

    public Optional<ChatSessionMessagesCacheValue> getSessionMessages(String sessionId) {
        Object cached = readValue(buildSessionMessagesKey(sessionId));
        if (cached == null) {
            return Optional.empty();
        }

        ChatSessionMessagesCacheValue cacheValue = objectMapper.convertValue(cached, ChatSessionMessagesCacheValue.class);
        if (cacheValue.getMessages() == null) {
            cacheValue.setMessages(new ArrayList<>());
        }
        return Optional.of(cacheValue);
    }

    public void cacheSessionMessages(String sessionId, List<ChatMessage> messages) {
        List<ChatMessage> safeMessages = messages == null ? Collections.emptyList() : messages;
        boolean complete = safeMessages.size() <= MAX_CACHED_MESSAGES;
        int start = Math.max(0, safeMessages.size() - MAX_CACHED_MESSAGES);
        List<ChatMessage> cachedMessages = new ArrayList<>(safeMessages.subList(start, safeMessages.size()));
        ChatSessionMessagesCacheValue cacheValue = new ChatSessionMessagesCacheValue(cachedMessages, complete);
        writeValue(buildSessionMessagesKey(sessionId), cacheValue, SESSION_MESSAGES_TTL_MINUTES);
    }

    public void evictSessionMessages(String sessionId) {
        if (sessionId != null && !sessionId.trim().isEmpty()) {
            redisTemplate.delete(buildSessionMessagesKey(sessionId));
        }
    }

    private Object readValue(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (SerializationException | IllegalArgumentException e) {
            log.warn("Failed to deserialize Redis cache, deleting key={}", key, e);
            redisTemplate.delete(key);
            return null;
        } catch (Exception e) {
            log.warn("Failed to read Redis cache, key={}", key, e);
            return null;
        }
    }

    private void writeValue(String key, Object value, long ttlMinutes) {
        try {
            redisTemplate.opsForValue().set(key, value, ttlMinutes, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to write Redis cache, key={}", key, e);
        }
    }

    private <T> List<T> convertList(Object value, Class<T> elementType) {
        if (!(value instanceof List<?>)) {
            return null;
        }

        List<?> list = (List<?>) value;
        List<T> result = new ArrayList<>(list.size());
        for (Object item : list) {
            result.add(objectMapper.convertValue(item, elementType));
        }
        return result;
    }

    private String buildUserSessionsKey(Long userId) {
        return USER_SESSIONS_KEY_PREFIX + userId;
    }

    private String buildSessionMessagesKey(String sessionId) {
        return SESSION_MESSAGES_KEY_PREFIX + sessionId;
    }

    private static ObjectMapper createCacheObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return objectMapper;
    }
}
