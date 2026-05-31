package com.medical.chat.service.impl;

import com.medical.chat.client.SessionServiceClient;
import com.medical.chat.client.dto.SessionCreateResponse;
import com.medical.chat.client.dto.SessionDto;
import com.medical.chat.client.dto.SessionMessageDto;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.service.ChatArchiveService;
import com.medical.common.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatSessionServiceImplTest {

    private SessionServiceClient sessionServiceClient;
    private ChatArchiveService chatArchiveService;
    private ChatSessionServiceImpl chatSessionService;

    @BeforeEach
    void setUp() {
        sessionServiceClient = mock(SessionServiceClient.class);
        chatArchiveService = mock(ChatArchiveService.class);
        chatSessionService = new ChatSessionServiceImpl(sessionServiceClient, chatArchiveService);
    }

    @Test
    void shouldCreateSessionThroughSessionService() {
        SessionCreateResponse response = new SessionCreateResponse();
        response.setSessionId("s1");
        response.setTitle("新会话");
        response.setCreatedAt(LocalDateTime.of(2026, 5, 7, 12, 0));
        when(sessionServiceClient.createSession(1L, null)).thenReturn(Result.success(response));

        ChatSession session = chatSessionService.createSession(1L, null);

        assertEquals("s1", session.getSessionId());
        assertEquals("新会话", session.getTitle());
        assertEquals(response.getCreatedAt(), session.getCreateTime());
    }

    @Test
    void shouldMapRemoteMessagesToLocalChatMessages() {
        SessionMessageDto first = new SessionMessageDto();
        first.setRole("user");
        first.setContent("hi");
        first.setTimestamp(LocalDateTime.of(2026, 5, 7, 12, 1));
        SessionMessageDto second = new SessionMessageDto();
        second.setRole("assistant");
        second.setContent("hello");
        second.setTimestamp(LocalDateTime.of(2026, 5, 7, 12, 2));
        when(sessionServiceClient.getMessages("session-1")).thenReturn(Result.success(List.of(first, second)));

        List<ChatMessage> messages = chatSessionService.getSessionMessages("session-1");

        assertEquals(2, messages.size());
        assertEquals("hi", messages.get(0).getContent());
        assertEquals(second.getTimestamp(), messages.get(1).getCreateTime());
    }

    @Test
    void shouldDeleteArchiveAfterRemoteDeletionSucceeds() {
        when(sessionServiceClient.deleteSession("session-2", 9L)).thenReturn(Result.success());

        chatSessionService.deleteSession("session-2", 9L);

        verify(chatArchiveService).deleteSessionArchive("session-2");
    }

    @Test
    void shouldCheckOwnershipFromRemoteSessionDocument() {
        SessionDto session = new SessionDto();
        session.setId("session-3");
        session.setUserId(12L);
        when(sessionServiceClient.getSession("session-3")).thenReturn(Result.success(session));

        assertTrue(chatSessionService.isSessionOwnedByUser("session-3", 12L));
    }
}
