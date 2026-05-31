package com.medical.chat.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ChatStreamingService {

    void streamQuestion(String question, String sessionId, Long userId, String modelKey, SseEmitter emitter);

    void streamQuestion(String question, String sessionId, Long userId, String modelKey, String metadataFilter, SseEmitter emitter);
}
