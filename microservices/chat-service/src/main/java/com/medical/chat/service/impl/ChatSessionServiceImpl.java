package com.medical.chat.service.impl;

import com.medical.chat.client.SessionServiceClient;
import com.medical.chat.client.dto.AddSessionMessageRequest;
import com.medical.chat.client.dto.SessionCreateResponse;
import com.medical.chat.client.dto.SessionDto;
import com.medical.chat.client.dto.SessionMessageDto;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.service.ChatArchiveService;
import com.medical.chat.service.ChatSessionService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl implements ChatSessionService {

    private final SessionServiceClient sessionServiceClient;
    private final ChatArchiveService chatArchiveService;

    @Override
    public List<ChatSession> getUserSessions(Long userId) {
        Result<List<SessionDto>> result = sessionServiceClient.getUserSessions(userId);
        ensureSuccess(result, "Failed to load user sessions");
        List<SessionDto> sessions = result.getData();
        if (sessions == null) {
            return Collections.emptyList();
        }
        return sessions.stream()
                .filter(Objects::nonNull)
                .map(this::toChatSession)
                .collect(Collectors.toList());
    }

    @Override
    public ChatSession createSession(Long userId, String title) {
        Result<SessionCreateResponse> result = sessionServiceClient.createSession(userId, title);
        ensureSuccess(result, "Failed to create session");
        SessionCreateResponse data = result.getData();
        if (data == null) {
            throw new RuntimeException("Session service returned empty create payload");
        }

        ChatSession session = new ChatSession();
        session.setSessionId(data.getSessionId());
        session.setUserId(userId);
        session.setTitle(data.getTitle());
        session.setCreateTime(data.getCreatedAt());
        session.setUpdateTime(data.getCreatedAt());
        return session;
    }

    @Override
    public void deleteSession(String sessionId, Long userId) {
        Result<Void> result = sessionServiceClient.deleteSession(sessionId, userId);
        ensureSuccess(result, "Failed to delete session");
        chatArchiveService.deleteSessionArchive(sessionId);
    }

    @Override
    public List<ChatMessage> getSessionMessages(String sessionId) {
        Result<List<SessionMessageDto>> result = sessionServiceClient.getMessages(sessionId);
        ensureSuccess(result, "Failed to load session messages");
        return toChatMessages(result.getData());
    }

    @Override
    public List<ChatMessage> getRecentSessionMessages(String sessionId, int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }

        int maxTurns = Math.max(1, (limit + 1) / 2);
        Result<List<SessionMessageDto>> result = sessionServiceClient.getContext(sessionId, maxTurns);
        ensureSuccess(result, "Failed to load session context");
        List<ChatMessage> messages = toChatMessages(result.getData());
        if (messages.size() <= limit) {
            return messages;
        }
        return messages.subList(messages.size() - limit, messages.size());
    }

    @Override
    public void addMessage(String sessionId, String role, String content) {
        Result<Void> result = sessionServiceClient.addMessage(
                sessionId,
                new AddSessionMessageRequest(role, content, null)
        );
        ensureSuccess(result, "Failed to append message");
    }

    @Override
    public void updateSessionTitle(String sessionId, String title) {
        log.debug("Session title updates are owned by session-service. sessionId={}, title={}", sessionId, title);
    }

    @Override
    public boolean isSessionOwnedByUser(String sessionId, Long userId) {
        ChatSession session = getSessionOrNull(sessionId);
        return session != null && Objects.equals(session.getUserId(), userId);
    }

    @Override
    public LocalDateTime getLastUserMessageTime(String sessionId) {
        List<ChatMessage> messages = getSessionMessages(sessionId);
        for (int i = messages.size() - 1; i >= 0; i--) {
            ChatMessage message = messages.get(i);
            if ("user".equals(message.getRole())) {
                return message.getCreateTime();
            }
        }
        return null;
    }

    @Override
    public Long getSessionUserId(String sessionId) {
        ChatSession session = getSessionOrNull(sessionId);
        return session != null ? session.getUserId() : null;
    }

    private ChatSession getSessionOrNull(String sessionId) {
        Result<SessionDto> result = sessionServiceClient.getSession(sessionId);
        if (result == null || result.getCode() == null || result.getCode() != 200) {
            return null;
        }
        SessionDto data = result.getData();
        return data == null ? null : toChatSession(data);
    }

    private List<ChatMessage> toChatMessages(List<SessionMessageDto> messages) {
        if (messages == null) {
            return Collections.emptyList();
        }
        return messages.stream()
                .filter(Objects::nonNull)
                .map(this::toChatMessage)
                .collect(Collectors.toList());
    }

    private ChatSession toChatSession(SessionDto dto) {
        ChatSession session = new ChatSession();
        session.setSessionId(dto.getId());
        session.setUserId(dto.getUserId());
        session.setTitle(dto.getTitle());
        session.setCreateTime(dto.getCreatedAt());
        session.setUpdateTime(dto.getUpdatedAt());
        return session;
    }

    private ChatMessage toChatMessage(SessionMessageDto dto) {
        ChatMessage message = new ChatMessage();
        message.setRole(dto.getRole());
        message.setContent(dto.getContent());
        message.setCreateTime(dto.getTimestamp());
        return message;
    }

    private void ensureSuccess(Result<?> result, String fallbackMessage) {
        if (result == null) {
            throw new RuntimeException(fallbackMessage);
        }
        if (result.getCode() == null || result.getCode() != 200) {
            throw new RuntimeException(result.getMessage() != null ? result.getMessage() : fallbackMessage);
        }
    }
}
