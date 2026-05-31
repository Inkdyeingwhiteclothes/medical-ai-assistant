package com.medical.chat.service;

import com.medical.chat.publisher.EventPublisher;
import com.medical.common.event.MessageAddedEvent;
import com.medical.common.event.UsageRecordedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatEventService {

    private static final String CHAT_COMPLETED_ACTION = "chat.completed";

    private final EventPublisher eventPublisher;

    public void publishMessageAdded(String sessionId, Long userId, String role, String content, String reasoning) {
        MessageAddedEvent event = new MessageAddedEvent(
                sessionId,
                userId,
                role,
                content,
                reasoning,
                LocalDateTime.now()
        );
        log.debug("Publishing message.added event: sessionId={}, userId={}, role={}", sessionId, userId, role);
        eventPublisher.publishMessageAdded(event);
    }

    public void publishUsageRecorded(Long userId, String sessionId, String modelKey, boolean stream, String question, String answer) {
        Map<String, Object> details = new HashMap<>();
        details.put("model", modelKey);
        details.put("stream", stream);
        details.put("questionLength", safeLength(question));
        details.put("answerLength", safeLength(answer));

        UsageRecordedEvent event = new UsageRecordedEvent(
                userId,
                sessionId,
                CHAT_COMPLETED_ACTION,
                details,
                LocalDateTime.now()
        );
        log.debug("Publishing usage.recorded event: sessionId={}, userId={}, action={}", sessionId, userId, CHAT_COMPLETED_ACTION);
        eventPublisher.publishUsageRecorded(event);
    }

    private int safeLength(String value) {
        return value == null ? 0 : value.length();
    }
}
