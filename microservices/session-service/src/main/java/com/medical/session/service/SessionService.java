package com.medical.session.service;

import com.medical.common.event.MessageAddedEvent;
import com.medical.session.dto.SessionImportRequest;
import com.medical.session.entity.ChatSession;
import com.medical.session.publisher.EventPublisher;
import com.medical.session.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private static final String SESSION_CACHE_PREFIX = "session:";
    private static final long CACHE_EXPIRE_MINUTES = 30;
    private static final String DEFAULT_SESSION_TITLE = "新会话";

    private final ChatSessionRepository sessionRepository;
    private final RedisTemplate<String, ChatSession> redisTemplate;
    private final EventPublisher eventPublisher;

    public ChatSession createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setId(UUID.randomUUID().toString());
        session.setUserId(userId);
        session.setTitle(hasText(title) ? title.trim() : DEFAULT_SESSION_TITLE);
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());

        ChatSession.Metadata metadata = new ChatSession.Metadata();
        metadata.setTotalMessages(0);
        session.setMetadata(metadata);

        sessionRepository.save(session);
        cacheSession(session);

        log.info("Created chat session in MongoDB. sessionId={}, userId={}", session.getId(), userId);
        return session;
    }

    public List<ChatSession> getUserSessions(Long userId) {
        return sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public ChatSession getSession(String sessionId) {
        String cacheKey = SESSION_CACHE_PREFIX + sessionId;
        ChatSession session = null;

        try {
            session = redisTemplate.opsForValue().get(cacheKey);
        } catch (SerializationException e) {
            log.warn("Failed to deserialize session cache, evicting key={}", cacheKey, e);
            redisTemplate.delete(cacheKey);
        }

        if (session != null) {
            log.info("Redis cache hit for session. sessionId={}, cacheKey={}", sessionId, cacheKey);
            return session;
        }

        log.info("Redis cache miss for session. sessionId={}, cacheKey={}, fallback=MongoDB", sessionId, cacheKey);
        session = sessionRepository.findById(sessionId).orElse(null);
        if (session != null) {
            cacheSession(session);
            log.info("Loaded session from MongoDB and refreshed Redis cache. sessionId={}, messageCount={}",
                    sessionId, session.getMessages() == null ? 0 : session.getMessages().size());
        } else {
            log.info("Session not found in MongoDB after Redis miss. sessionId={}", sessionId);
        }
        return session;
    }

    public List<ChatSession.Message> getSessionMessages(String sessionId) {
        ChatSession session = getSession(sessionId);
        if (session == null || session.getMessages() == null) {
            log.info("Session messages resolved empty. sessionId={}", sessionId);
            return Collections.emptyList();
        }
        log.info("Resolved session messages. sessionId={}, messageCount={}", sessionId, session.getMessages().size());
        return new ArrayList<>(session.getMessages());
    }

    public void addMessage(String sessionId, String role, String content, String reasoning) {
        ChatSession session = getSession(sessionId);
        if (session == null) {
            throw new RuntimeException("Session not found");
        }

        LocalDateTime messageTime = LocalDateTime.now();
        appendMessage(session, role, content, reasoning, messageTime);
        publishMessageAdded(session, role, content, reasoning, messageTime);
    }

    public void addMessageOrCreateSession(String sessionId,
                                          Long userId,
                                          String role,
                                          String content,
                                          String reasoning,
                                          LocalDateTime messageTime) {
        ChatSession session = getSession(sessionId);
        if (session == null) {
            session = createProjectedSession(sessionId, userId, messageTime);
        }

        appendMessage(session, role, content, reasoning, messageTime);
    }

    public List<ChatSession.Message> getSessionContext(String sessionId, int maxTurns) {
        ChatSession session = getSession(sessionId);
        if (session == null || session.getMessages() == null || session.getMessages().isEmpty()) {
            log.info("Session context resolved empty. sessionId={}, maxTurns={}", sessionId, maxTurns);
            return Collections.emptyList();
        }

        List<ChatSession.Message> messages = session.getMessages();
        int maxMessages = Math.max(1, maxTurns) * 2;
        int startIndex = Math.max(0, messages.size() - maxMessages);
        List<ChatSession.Message> context = new ArrayList<>(messages.subList(startIndex, messages.size()));
        log.info("Resolved session context. sessionId={}, maxTurns={}, returnedMessages={}, totalMessages={}",
                sessionId, maxTurns, context.size(), messages.size());
        return context;
    }

    public void deleteSession(String sessionId, Long userId) {
        ChatSession session = getSession(sessionId);
        if (session == null) {
            throw new RuntimeException("Session not found");
        }
        if (!session.getUserId().equals(userId)) {
            throw new RuntimeException("No permission to delete this session");
        }

        sessionRepository.deleteById(sessionId);
        redisTemplate.delete(SESSION_CACHE_PREFIX + sessionId);
        log.info("Deleted session from MongoDB. sessionId={}", sessionId);
    }

    public boolean importSession(SessionImportRequest request) {
        if (request == null || !hasText(request.getSessionId())) {
            throw new IllegalArgumentException("sessionId must not be blank");
        }
        if (sessionRepository.existsById(request.getSessionId())) {
            log.warn("Skipped importing existing MongoDB session. sessionId={}", request.getSessionId());
            return false;
        }

        ChatSession session = new ChatSession();
        session.setId(request.getSessionId());
        session.setUserId(request.getUserId());
        session.setTitle(hasText(request.getTitle()) ? request.getTitle().trim() : DEFAULT_SESSION_TITLE);
        session.setCreatedAt(request.getCreatedAt() != null ? request.getCreatedAt() : LocalDateTime.now());
        session.setUpdatedAt(request.getUpdatedAt() != null ? request.getUpdatedAt() : session.getCreatedAt());

        List<ChatSession.Message> messages = new ArrayList<>();
        if (request.getMessages() != null) {
            for (SessionImportRequest.SessionMessage importedMessage : request.getMessages()) {
                if (importedMessage == null) {
                    continue;
                }
                ChatSession.Message message = new ChatSession.Message();
                message.setRole(importedMessage.getRole());
                message.setContent(importedMessage.getContent());
                message.setReasoning(importedMessage.getReasoning());
                message.setTimestamp(importedMessage.getTimestamp());
                messages.add(message);
            }
        }
        session.setMessages(messages);

        ChatSession.Metadata metadata = new ChatSession.Metadata();
        metadata.setTotalMessages(messages.size());
        metadata.setLastMessageTime(messages.isEmpty() ? null : messages.get(messages.size() - 1).getTimestamp());
        session.setMetadata(metadata);

        sessionRepository.save(session);
        cacheSession(session);
        log.info("Imported session into MongoDB. sessionId={}, messages={}", session.getId(), messages.size());
        return true;
    }

    private ChatSession createProjectedSession(String sessionId, Long userId, LocalDateTime messageTime) {
        LocalDateTime effectiveTime = messageTime != null ? messageTime : LocalDateTime.now();

        ChatSession session = new ChatSession();
        session.setId(sessionId);
        session.setUserId(userId);
        session.setTitle(DEFAULT_SESSION_TITLE);
        session.setCreatedAt(effectiveTime);
        session.setUpdatedAt(effectiveTime);

        ChatSession.Metadata metadata = new ChatSession.Metadata();
        metadata.setTotalMessages(0);
        session.setMetadata(metadata);

        sessionRepository.save(session);
        cacheSession(session);
        return session;
    }

    private void appendMessage(ChatSession session,
                               String role,
                               String content,
                               String reasoning,
                               LocalDateTime messageTime) {
        LocalDateTime effectiveTime = messageTime != null ? messageTime : LocalDateTime.now();

        if (session.getMessages() == null) {
            session.setMessages(new ArrayList<>());
        }
        if (session.getMetadata() == null) {
            ChatSession.Metadata metadata = new ChatSession.Metadata();
            metadata.setTotalMessages(0);
            session.setMetadata(metadata);
        }

        ChatSession.Message message = new ChatSession.Message();
        message.setRole(role);
        message.setContent(content);
        message.setReasoning(reasoning);
        message.setTimestamp(effectiveTime);

        session.getMessages().add(message);
        session.setUpdatedAt(effectiveTime);
        session.getMetadata().setTotalMessages(session.getMessages().size());
        session.getMetadata().setLastMessageTime(effectiveTime);

        if ("user".equals(role) && DEFAULT_SESSION_TITLE.equals(session.getTitle()) && hasText(content)) {
            String normalized = content.trim();
            session.setTitle(normalized.length() > 20 ? normalized.substring(0, 20) + "..." : normalized);
        }

        sessionRepository.save(session);
        cacheSession(session);
    }

    private void publishMessageAdded(ChatSession session,
                                     String role,
                                     String content,
                                     String reasoning,
                                     LocalDateTime timestamp) {
        MessageAddedEvent event = new MessageAddedEvent(
                session.getId(),
                session.getUserId(),
                role,
                content,
                reasoning,
                timestamp
        );
        eventPublisher.publishMessageAdded(event);
    }

    private void cacheSession(ChatSession session) {
        String cacheKey = SESSION_CACHE_PREFIX + session.getId();
        redisTemplate.opsForValue().set(cacheKey, session, CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        log.debug("Updated Redis session cache. sessionId={}, cacheKey={}, ttlMinutes={}, messageCount={}",
                session.getId(), cacheKey, CACHE_EXPIRE_MINUTES, session.getMessages() == null ? 0 : session.getMessages().size());
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
