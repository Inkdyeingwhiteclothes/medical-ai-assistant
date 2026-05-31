package com.medical.chat.service;

import com.medical.chat.publisher.EventPublisher;
import com.medical.common.event.MessageAddedEvent;
import com.medical.common.event.UsageRecordedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ChatEventServiceTest {

    private EventPublisher eventPublisher;
    private ChatEventService chatEventService;

    @BeforeEach
    void setUp() {
        eventPublisher = mock(EventPublisher.class);
        chatEventService = new ChatEventService(eventPublisher);
    }

    @Test
    void shouldPublishMessageAddedEventWithExpectedPayload() {
        chatEventService.publishMessageAdded("session-1", 7L, "assistant", "answer", null);

        ArgumentCaptor<MessageAddedEvent> captor = ArgumentCaptor.forClass(MessageAddedEvent.class);
        verify(eventPublisher).publishMessageAdded(captor.capture());

        MessageAddedEvent event = captor.getValue();
        assertEquals("session-1", event.getSessionId());
        assertEquals(7L, event.getUserId());
        assertEquals("assistant", event.getRole());
        assertEquals("answer", event.getContent());
        assertNull(event.getReasoning());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void shouldPublishUsageRecordedEventWithStableDetails() {
        chatEventService.publishUsageRecorded(9L, "session-2", "deepseek-v4-flash", true, "hello", "world");

        ArgumentCaptor<UsageRecordedEvent> captor = ArgumentCaptor.forClass(UsageRecordedEvent.class);
        verify(eventPublisher).publishUsageRecorded(captor.capture());

        UsageRecordedEvent event = captor.getValue();
        assertEquals(9L, event.getUserId());
        assertEquals("session-2", event.getSessionId());
        assertEquals("chat.completed", event.getAction());
        assertEquals("deepseek-v4-flash", event.getDetails().get("model"));
        assertEquals(true, event.getDetails().get("stream"));
        assertEquals(5, event.getDetails().get("questionLength"));
        assertEquals(5, event.getDetails().get("answerLength"));
        assertFalse(event.getDetails().isEmpty());
        assertNotNull(event.getTimestamp());
    }
}
