package com.medical.chat.controller;

import com.medical.chat.config.AiModelProperties;
import com.medical.chat.dto.ChatRequestDTO;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.mapper.UserDailyUsageMapper;
import com.medical.chat.service.ChatEventService;
import com.medical.chat.service.ChatService;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.ChatStreamingService;
import com.medical.common.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatControllerTest {

    private ChatService chatService;
    private ChatEventService chatEventService;
    private ChatSessionService chatSessionService;
    private ChatStreamingService chatStreamingService;
    private UserDailyUsageMapper userDailyUsageMapper;
    private AiModelProperties aiModelProperties;
    private ChatController chatController;

    @BeforeEach
    void setUp() {
        chatService = mock(ChatService.class);
        chatEventService = mock(ChatEventService.class);
        chatSessionService = mock(ChatSessionService.class);
        chatStreamingService = mock(ChatStreamingService.class);
        userDailyUsageMapper = mock(UserDailyUsageMapper.class);
        aiModelProperties = new AiModelProperties();
        aiModelProperties.setDefaultModel("deepseek-v4-flash");
        chatController = new ChatController(
                chatService,
                chatEventService,
                chatSessionService,
                chatStreamingService,
                userDailyUsageMapper,
                aiModelProperties
        );
        ReflectionTestUtils.setField(chatController, "streamTimeoutMs", 300000L);
    }

    @Test
    void shouldPublishRabbitEventsAfterSyncChatPersistsLocally() {
        ChatRequestDTO requestDTO = new ChatRequestDTO();
        requestDTO.setQuestion("How are you?");
        requestDTO.setSessionId("session-1");
        requestDTO.setModel("deepseek-chat");

        when(chatSessionService.isSessionOwnedByUser("session-1", 12L)).thenReturn(true);
        when(chatService.sendQuestion("How are you?", "session-1", "deepseek-chat", null)).thenReturn("I am fine.");
        when(userDailyUsageMapper.insertOrIncrement(org.mockito.ArgumentMatchers.any())).thenReturn(1);

        Result<Map<String, String>> result = chatController.chat(requestDTO, 12L, "USER");

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("session-1", result.getData().get("sessionId"));
        assertEquals("I am fine.", result.getData().get("answer"));
        verify(chatSessionService).addMessage("session-1", "user", "How are you?");
        verify(chatSessionService).addMessage("session-1", "assistant", "I am fine.");
        verify(chatEventService).publishMessageAdded("session-1", 12L, "user", "How are you?", null);
        verify(chatEventService).publishMessageAdded("session-1", 12L, "assistant", "I am fine.", null);
        verify(chatEventService).publishUsageRecorded(12L, "session-1", "deepseek-v4-flash", false, "How are you?", "I am fine.");
        verify(userDailyUsageMapper, times(1)).insertOrIncrement(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shouldCreateSessionBeforeSyncChatWhenMissingSessionId() {
        ChatRequestDTO requestDTO = new ChatRequestDTO();
        requestDTO.setQuestion("Need help");

        ChatSession chatSession = ChatSession.builder()
                .sessionId("new-session")
                .userId(7L)
                .title("New")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        when(chatSessionService.createSession(7L, null)).thenReturn(chatSession);
        when(chatService.sendQuestion("Need help", "new-session", null, null)).thenReturn("Sure.");
        when(userDailyUsageMapper.insertOrIncrement(org.mockito.ArgumentMatchers.any())).thenReturn(1);

        Result<Map<String, String>> result = chatController.chat(requestDTO, 7L, "USER");

        assertEquals(200, result.getCode());
        assertEquals("new-session", result.getData().get("sessionId"));
        verify(chatEventService).publishUsageRecorded(7L, "new-session", "deepseek-v4-flash", false, "Need help", "Sure.");
    }

    @Test
    void shouldUseConfiguredStreamTimeout() {
        ChatRequestDTO requestDTO = new ChatRequestDTO();
        requestDTO.setQuestion("Stream this");
        requestDTO.setSessionId("stream-session");

        when(chatSessionService.isSessionOwnedByUser("stream-session", 3L)).thenReturn(true);
        ReflectionTestUtils.setField(chatController, "streamTimeoutMs", 456000L);

        SseEmitter emitter = chatController.streamChat(requestDTO, 3L, "USER");

        assertEquals(456000L, ReflectionTestUtils.getField(emitter, "timeout"));
        verify(chatStreamingService).streamQuestion("Stream this", "stream-session", 3L, null, null, emitter);
    }
}
