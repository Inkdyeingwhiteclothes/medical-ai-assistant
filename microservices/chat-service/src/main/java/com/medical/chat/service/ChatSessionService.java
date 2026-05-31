package com.medical.chat.service;

import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;

import java.time.LocalDateTime;
import java.util.List;

public interface ChatSessionService {
    List<ChatSession> getUserSessions(Long userId);
    ChatSession createSession(Long userId, String title);
    void deleteSession(String sessionId, Long userId);
    List<ChatMessage> getSessionMessages(String sessionId);
    List<ChatMessage> getRecentSessionMessages(String sessionId, int limit);
    void addMessage(String sessionId, String role, String content);
    void updateSessionTitle(String sessionId, String title);
    boolean isSessionOwnedByUser(String sessionId, Long userId);
    LocalDateTime getLastUserMessageTime(String sessionId);
    Long getSessionUserId(String sessionId);
}
