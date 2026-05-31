package com.medical.chat.service.impl;

import com.medical.chat.config.AiModelProperties;
import com.medical.chat.mapper.UserDailyUsageMapper;
import com.medical.chat.service.ChatEventService;
import com.medical.chat.service.ChatService;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.PromptConfigService;
import com.medical.chat.service.RAGService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatStreamingServiceImplTest {

    private ChatSessionService chatSessionService;
    private UserDailyUsageMapper userDailyUsageMapper;
    private ChatEventService chatEventService;
    private RAGService ragService;
    private ChatStreamingServiceImpl chatStreamingService;

    @BeforeEach
    void setUp() {
        ChatService chatService = mock(ChatService.class);
        chatEventService = mock(ChatEventService.class);
        chatSessionService = mock(ChatSessionService.class);
        org.springframework.web.reactive.function.client.WebClient webClient = mock(org.springframework.web.reactive.function.client.WebClient.class);
        userDailyUsageMapper = mock(UserDailyUsageMapper.class);
        PromptConfigService promptConfigService = mock(PromptConfigService.class);
        ragService = mock(RAGService.class);
        AiModelProperties aiModelProperties = new AiModelProperties();
        chatStreamingService = new ChatStreamingServiceImpl(
                chatService,
                chatEventService,
                chatSessionService,
                webClient,
                userDailyUsageMapper,
                promptConfigService,
                ragService,
                aiModelProperties,
                Runnable::run
        );
    }

    @Test
    void shouldPersistAndPublishUsageForStreamingCompletion() {
        when(userDailyUsageMapper.insertOrIncrement(any())).thenReturn(1);

        chatStreamingService.persistChatCompletion("session-3", 22L, "deepseek-v4-pro", "question", "answer");

        verify(chatSessionService).addMessage("session-3", "user", "question");
        verify(chatSessionService).addMessage("session-3", "assistant", "answer");
        verify(chatEventService).publishUsageRecorded(22L, "session-3", "deepseek-v4-pro", true, "question", "answer");
        verify(userDailyUsageMapper).insertOrIncrement(any());
    }

    @Test
    void shouldSkipUsageEventWhenStreamingCompletionHasNoUserId() {
        chatStreamingService.persistChatCompletion("session-4", null, "deepseek-v4-pro", "question", "answer");

        verify(chatSessionService).addMessage("session-4", "user", "question");
        verify(chatSessionService).addMessage("session-4", "assistant", "answer");
        verify(chatEventService, never()).publishUsageRecorded(any(), any(), any(), anyBoolean(), any(), any());
        verify(userDailyUsageMapper, never()).insertOrIncrement(any());
    }

    @Test
    void shouldMarkTimedOutAndDisposeSubscriptionWithoutPersisting() {
        SseEmitter emitter = mock(SseEmitter.class);
        Disposable disposable = mock(Disposable.class);
        AtomicReference<Disposable> subscriptionRef = new AtomicReference<>(disposable);
        AtomicReference<?> lifecycle = new AtomicReference<>(enumValue("ACTIVE"));

        chatStreamingService.handleTimeout(emitter, unsafeLifecycle(lifecycle), subscriptionRef);

        verify(disposable).dispose();
        verify(emitter).complete();
        verify(chatSessionService, never()).addMessage(anyString(), anyString(), anyString());
    }

    @Test
    void shouldIgnoreCompletionAfterTimeout() {
        SseEmitter emitter = mock(SseEmitter.class);
        AtomicReference<Disposable> subscriptionRef = new AtomicReference<>();
        AtomicReference<?> lifecycle = new AtomicReference<>(enumValue("TIMED_OUT"));

        chatStreamingService.handleStreamCompletion(
                emitter,
                unsafeLifecycle(lifecycle),
                subscriptionRef,
                "session-5",
                1L,
                "deepseek-v4-flash",
                "question",
                new StringBuilder("answer"),
                java.util.Collections.emptyList()
        );

        verify(chatSessionService, never()).addMessage(anyString(), anyString(), anyString());
        verify(emitter, never()).complete();
    }

    @Test
    void shouldNormalizeTrailingCitationBlockBeforePersistingStreamingAnswer() {
        TestSseEmitter emitter = new TestSseEmitter();
        when(ragService.normalizeAnswerWithCitations("answer [1]\n\n参考来源：\n[1] duplicate", java.util.Collections.emptyList()))
                .thenReturn("answer [1]\n\n参考来源：\n[1] normalized");
        when(userDailyUsageMapper.insertOrIncrement(any())).thenReturn(1);

        chatStreamingService.handleStreamCompletion(
                emitter,
                unsafeLifecycle(new AtomicReference<>(enumValue("ACTIVE"))),
                new AtomicReference<>(),
                "session-stream",
                4L,
                "deepseek-v4-flash",
                "question",
                new StringBuilder("answer [1]\n\n参考来源：\n[1] duplicate"),
                java.util.Collections.emptyList()
        );

        verify(chatSessionService).addMessage("session-stream", "assistant", "answer [1]\n\n参考来源：\n[1] normalized");
    }

    @Test
    void shouldFinalizeQuickResponseWhenLifecycleIsStillActive() throws Exception {
        when(userDailyUsageMapper.insertOrIncrement(any())).thenReturn(1);
        TestSseEmitter emitter = new TestSseEmitter();

        invokeFinalizeSuccessfulResponse(
                emitter,
                unsafeLifecycle(new AtomicReference<>(enumValue("ACTIVE"))),
                "session-quick",
                8L,
                "deepseek-v4-pro",
                "hello",
                "answer"
        );

        verify(chatSessionService).addMessage("session-quick", "user", "hello");
        verify(chatSessionService).addMessage("session-quick", "assistant", "answer");
        verify(chatEventService).publishUsageRecorded(8L, "session-quick", "deepseek-v4-pro", true, "hello", "answer");
        org.junit.jupiter.api.Assertions.assertEquals(1, emitter.getEvents().size());
        org.junit.jupiter.api.Assertions.assertTrue(emitter.isCompleted());
    }

    @Test
    void shouldNotFinalizeSuccessfulResponseTwice() throws Exception {
        when(userDailyUsageMapper.insertOrIncrement(any())).thenReturn(1);
        SseEmitter emitter = mock(SseEmitter.class);
        AtomicReference lifecycle = unsafeLifecycle(new AtomicReference<>(enumValue("ACTIVE")));

        invokeFinalizeSuccessfulResponse(
                emitter,
                lifecycle,
                "session-once",
                9L,
                "deepseek-v4-pro",
                "hello",
                "answer"
        );
        invokeFinalizeSuccessfulResponse(
                emitter,
                lifecycle,
                "session-once",
                9L,
                "deepseek-v4-pro",
                "hello",
                "answer"
        );

        verify(chatSessionService, times(1)).addMessage("session-once", "user", "hello");
        verify(chatSessionService, times(1)).addMessage("session-once", "assistant", "answer");
        verify(chatEventService, times(1)).publishUsageRecorded(9L, "session-once", "deepseek-v4-pro", true, "hello", "answer");
    }

    @Test
    void shouldIgnoreSendAfterEmitterAlreadyCompleted() throws Exception {
        SseEmitter emitter = mock(SseEmitter.class);
        doThrow(new IllegalStateException("completed")).when(emitter).send(any());

        chatStreamingService.handleStreamError(
                emitter,
                unsafeLifecycle(new AtomicReference<>(enumValue("ACTIVE"))),
                new AtomicReference<>(),
                "failure",
                new RuntimeException("boom")
        );

        verify(emitter).complete();
    }

    @Test
    void shouldSendErrorInsteadOfDoneWhenPersistenceFails() {
        TestSseEmitter emitter = new TestSseEmitter();
        doThrow(new RuntimeException("session-service unavailable"))
                .when(chatSessionService).addMessage("session-fail", "assistant", "answer");

        chatStreamingService.persistAndFinalize(
                emitter,
                "session-fail",
                3L,
                "deepseek-v4-flash",
                "question",
                "answer"
        );

        verify(chatSessionService).addMessage("session-fail", "user", "question");
        verify(chatSessionService).addMessage("session-fail", "assistant", "answer");
        verify(chatEventService, never()).publishUsageRecorded(any(), any(), any(), anyBoolean(), any(), any());
        org.junit.jupiter.api.Assertions.assertEquals(1, emitter.getEvents().size());
        org.junit.jupiter.api.Assertions.assertTrue(emitter.isCompleted());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private AtomicReference unsafeLifecycle(AtomicReference<?> lifecycle) {
        return (AtomicReference) lifecycle;
    }

    private Enum<?> enumValue(String name) {
        Class<?>[] declaredClasses = ChatStreamingServiceImpl.class.getDeclaredClasses();
        for (Class<?> declaredClass : declaredClasses) {
            if ("StreamLifecycle".equals(declaredClass.getSimpleName())) {
                return Enum.valueOf((Class<? extends Enum>) declaredClass.asSubclass(Enum.class), name);
            }
        }
        throw new IllegalStateException("StreamLifecycle enum not found");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void invokeFinalizeSuccessfulResponse(SseEmitter emitter,
                                                 AtomicReference lifecycle,
                                                 String sessionId,
                                                 Long userId,
                                                 String modelKey,
                                                 String question,
                                                 String answer) throws Exception {
        Method method = ChatStreamingServiceImpl.class.getDeclaredMethod(
                "finalizeSuccessfulResponse",
                SseEmitter.class,
                AtomicReference.class,
                String.class,
                Long.class,
                String.class,
                String.class,
                String.class
        );
        method.setAccessible(true);
        method.invoke(chatStreamingService, emitter, lifecycle, sessionId, userId, modelKey, question, answer);
    }
}
