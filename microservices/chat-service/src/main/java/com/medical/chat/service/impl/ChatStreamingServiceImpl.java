package com.medical.chat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.chat.config.AiModelProperties;
import com.medical.chat.dto.FewShotExampleDTO;
import com.medical.chat.dto.PromptConfigDTO;
import com.medical.chat.dto.RetrievedReferenceDTO;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.UserDailyUsage;
import com.medical.chat.mapper.UserDailyUsageMapper;
import com.medical.chat.service.ChatEventService;
import com.medical.chat.service.ChatService;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.ChatStreamingService;
import com.medical.chat.service.PromptConfigService;
import com.medical.chat.service.RAGService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatStreamingServiceImpl implements ChatStreamingService {

    private enum StreamLifecycle {
        ACTIVE,
        PERSISTING,
        TIMED_OUT,
        ERRORED,
        COMPLETED
    }

    private final ChatService chatService;
    private final ChatEventService chatEventService;
    private final ChatSessionService chatSessionService;
    private final WebClient webClient;
    private final UserDailyUsageMapper userDailyUsageMapper;
    private final PromptConfigService promptConfigService;
    private final RAGService ragService;
    private final AiModelProperties aiModelProperties;
    @Qualifier("streamingPersistenceExecutor")
    private final Executor streamingPersistenceExecutor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.thinking.enabled:true}")
    private boolean thinkingEnabled;

    @Value("${performance.quick_response.enabled:true}")
    private boolean quickResponseEnabled;

    @Value("${prompt.context.max_turns:5}")
    private int maxContextTurns;

    @Value("${prompt.fewshot.enabled:true}")
    private boolean fewShotEnabled;

    @Value("${rag.enabled:true}")
    private boolean ragEnabled;

    @Override
    public void streamQuestion(String question, String sessionId, Long userId, String modelKey, SseEmitter emitter) {
        streamQuestion(question, sessionId, userId, modelKey, null, emitter);
    }

    @Override
    public void streamQuestion(String question, String sessionId, Long userId, String modelKey, String metadataFilter, SseEmitter emitter) {
        StringBuilder fullAnswer = new StringBuilder();
        StringBuilder fullReasoning = new StringBuilder();
        AtomicReference<StreamLifecycle> lifecycle = new AtomicReference<>(StreamLifecycle.ACTIVE);
        AtomicReference<Disposable> subscriptionRef = new AtomicReference<>();

        emitter.onCompletion(() -> log.debug("SSE completed for session {}", sessionId));
        emitter.onTimeout(() -> {
            log.warn("SSE timed out for session {}", sessionId);
            handleTimeout(emitter, lifecycle, subscriptionRef);
        });
        emitter.onError(e -> log.warn("SSE error callback for session {}: {}", sessionId, e.getMessage()));

        try {
            String resolvedModelKey = resolveModelKey(modelKey);
            AiModelProperties.ModelConfig modelConfig = resolveModelConfig(resolvedModelKey);

            if (quickResponseEnabled && isSimpleGreeting(question)) {
                log.info("Streaming request detected a greeting, using quick response. model={}", resolvedModelKey);
                String answer = chatService.sendQuestion(question, sessionId, resolvedModelKey, metadataFilter);
                if (lifecycle.get() == StreamLifecycle.ACTIVE) {
                    sendContent(emitter, answer);
                    fullAnswer.append(answer);
                    finalizeSuccessfulResponse(emitter, lifecycle, sessionId, userId, resolvedModelKey, question, fullAnswer.toString());
                }
                return;
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelConfig.getModelName());

            List<Map<String, String>> messages = new ArrayList<>();
            PromptConfigDTO promptConfig = promptConfigService.getConfig();
            List<RetrievedReferenceDTO> references = ragEnabled
                    ? ragService.retrieveRelevantReferences(question, metadataFilter)
                    : Collections.emptyList();
            String systemPrompt = buildStreamingSystemPrompt(promptConfig, references);

            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);

            appendFewShotMessages(messages, promptConfig);
            appendHistoryMessages(messages, sessionId);

            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", question);
            messages.add(userMessage);

            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);
            requestBody.put("stream", true);

            log.info("Sending streaming request to AI. sessionId={}, messageCount={}, model={}",
                    sessionId, messages.size(), resolvedModelKey);

            if (thinkingEnabled) {
                Map<String, String> thinking = new HashMap<>();
                thinking.put("type", "enabled");
                requestBody.put("thinking", thinking);
            }

            Flux<DataBuffer> bodyFlux = webClient.post()
                    .uri(modelConfig.getUrl())
                    .headers(headers -> {
                        if (hasText(modelConfig.getKey())) {
                            headers.setBearerAuth(modelConfig.getKey().trim());
                        }
                    })
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToFlux(DataBuffer.class);

            AtomicReference<StringBuilder> lineBuffer = new AtomicReference<>(new StringBuilder());

            Disposable subscription = bodyFlux.subscribe(
                    dataBuffer -> {
                        if (lifecycle.get() != StreamLifecycle.ACTIVE) {
                            DataBufferUtils.release(dataBuffer);
                            return;
                        }

                        int count = dataBuffer.readableByteCount();
                        byte[] bytes = new byte[count];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);

                        String chunk = new String(bytes, 0, count, StandardCharsets.UTF_8);
                        StringBuilder sb = lineBuffer.get();
                        sb.append(chunk);

                        int idx;
                        while (lifecycle.get() == StreamLifecycle.ACTIVE && (idx = sb.indexOf("\n")) >= 0) {
                            String line = sb.substring(0, idx).trim();
                            sb.delete(0, idx + 1);

                            if (line.isEmpty() || line.equals("data: [DONE]")) {
                                continue;
                            }
                            if (line.startsWith("data: ")) {
                                consumeStreamLine(emitter, lifecycle, line.substring(6), fullAnswer, fullReasoning);
                            }
                        }
                    },
                    error -> handleStreamError(emitter, lifecycle, subscriptionRef,
                            "AI service is temporarily unavailable, please try again later.", error),
                    () -> handleStreamCompletion(emitter, lifecycle, subscriptionRef,
                            sessionId, userId, resolvedModelKey, question, fullAnswer, references)
            );
            subscriptionRef.set(subscription);
        } catch (Exception e) {
            handleStreamError(emitter, lifecycle, subscriptionRef, e.getMessage(), e);
        }
    }

    void handleTimeout(SseEmitter emitter,
                       AtomicReference<StreamLifecycle> lifecycle,
                       AtomicReference<Disposable> subscriptionRef) {
        if (!lifecycle.compareAndSet(StreamLifecycle.ACTIVE, StreamLifecycle.TIMED_OUT)) {
            return;
        }

        disposeSubscription(subscriptionRef);
        sendError(emitter, "Request timed out before the model completed the response.");
        completeEmitter(emitter);
    }

    void handleStreamCompletion(SseEmitter emitter,
                                AtomicReference<StreamLifecycle> lifecycle,
                                AtomicReference<Disposable> subscriptionRef,
                                String sessionId,
                                Long userId,
                                String modelKey,
                                String question,
                                StringBuilder fullAnswer,
                                List<RetrievedReferenceDTO> references) {
        if (!lifecycle.compareAndSet(StreamLifecycle.ACTIVE, StreamLifecycle.COMPLETED)) {
            return;
        }

        disposeSubscription(subscriptionRef);

        String currentAnswer = fullAnswer.toString();
        String normalizedAnswer = ragService.normalizeAnswerWithCitations(currentAnswer, references);
        if (!normalizedAnswer.equals(currentAnswer)) {
            if (normalizedAnswer.startsWith(currentAnswer)) {
                String normalizedSuffix = normalizedAnswer.substring(currentAnswer.length());
                if (!normalizedSuffix.isEmpty()) {
                    sendContent(emitter, normalizedSuffix);
                }
            } else {
                log.debug("Normalized streaming answer differs from streamed content without a pure suffix. sessionId={}", sessionId);
            }
            fullAnswer.setLength(0);
            fullAnswer.append(normalizedAnswer);
        }

        finalizeSuccessfulResponse(emitter, lifecycle, sessionId, userId, modelKey, question, fullAnswer.toString());
    }

    void handleStreamError(SseEmitter emitter,
                           AtomicReference<StreamLifecycle> lifecycle,
                           AtomicReference<Disposable> subscriptionRef,
                           String message,
                           Throwable error) {
        if (!lifecycle.compareAndSet(StreamLifecycle.ACTIVE, StreamLifecycle.ERRORED)) {
            log.debug("Ignoring stream error after terminal state: {}", error.getMessage());
            return;
        }

        disposeSubscription(subscriptionRef);
        log.error("Streaming request failed", error);
        sendError(emitter, message);
        completeEmitter(emitter);
    }

    void persistChatCompletion(String sessionId, Long userId, String modelKey, String question, String answer) {
        chatSessionService.addMessage(sessionId, "user", question);
        try {
            chatSessionService.addMessage(sessionId, "assistant", answer);
        } catch (Exception e) {
            log.error("Streaming persistence partially succeeded. user message was stored but assistant message failed. sessionId={}, userId={}",
                    sessionId, userId, e);
            throw e;
        }

        if (userId == null) {
            log.warn("Session {} completed without userId, skipping usage statistics event", sessionId);
            return;
        }

        updateDailyUsage(userId);
        chatEventService.publishUsageRecorded(userId, sessionId, modelKey, true, question, answer);
    }

    private void appendHistoryMessages(List<Map<String, String>> messages, String sessionId) {
        if (!hasText(sessionId)) {
            return;
        }

        try {
            List<ChatMessage> historyMessages = chatSessionService.getRecentSessionMessages(sessionId, maxContextTurns * 2);
            int maxHistoryMessages = maxContextTurns * 2;
            int startIndex = Math.max(0, historyMessages.size() - maxHistoryMessages);
            for (int i = startIndex; i < historyMessages.size(); i++) {
                ChatMessage msg = historyMessages.get(i);
                Map<String, String> historyMsg = new HashMap<>();
                historyMsg.put("role", msg.getRole());
                historyMsg.put("content", msg.getContent());
                messages.add(historyMsg);
            }
            log.debug("Loaded {} history messages (max {} turns)", historyMessages.size() - startIndex, maxContextTurns);
        } catch (Exception e) {
            log.warn("Failed to load history messages: {}", e.getMessage());
        }
    }

    private void consumeStreamLine(SseEmitter emitter,
                                   AtomicReference<StreamLifecycle> lifecycle,
                                   String json,
                                   StringBuilder fullAnswer,
                                   StringBuilder fullReasoning) {
        try {
            JsonNode node = objectMapper.readTree(json);
            JsonNode choices = node.get("choices");
            if (choices == null || !choices.isArray() || choices.size() == 0) {
                return;
            }

            JsonNode delta = choices.get(0).get("delta");
            if (delta == null) {
                return;
            }

            if (delta.has("reasoning_content")) {
                String reasoning = delta.get("reasoning_content").asText("");
                if (!reasoning.isEmpty() && lifecycle.get() == StreamLifecycle.ACTIVE) {
                    fullReasoning.append(reasoning);
                    sendReasoning(emitter, reasoning);
                }
            }
            if (delta.has("content")) {
                String content = delta.get("content").asText("");
                if (!content.isEmpty() && lifecycle.get() == StreamLifecycle.ACTIVE) {
                    fullAnswer.append(content);
                    sendContent(emitter, content);
                }
            }
        } catch (Exception e) {
            log.trace("Failed to parse NDJSON line: {}", e.getMessage());
        }
    }

    private boolean isSimpleGreeting(String question) {
        if (question == null || question.trim().isEmpty()) {
            return false;
        }

        String normalized = question.trim().toLowerCase();
        return normalized.equals("你好")
                || normalized.equals("hello")
                || normalized.equals("hi")
                || normalized.equals("嗨")
                || normalized.equals("您好")
                || normalized.equals("早上好")
                || normalized.equals("下午好")
                || normalized.equals("晚上好")
                || normalized.length() <= 2;
    }

    private String buildStreamingSystemPrompt(PromptConfigDTO promptConfig, List<RetrievedReferenceDTO> references) {
        if (references == null || references.isEmpty()) {
            return promptConfig.getBaseSystemPrompt() + "\n\n" + promptConfig.getMedicalDisclaimer();
        }

        log.info("Streaming RAG enabled, retrieved {} references", references.size());
        return promptConfig.getSystemPromptWithContext()
                + "\n\nReference materials:\n"
                + ragService.formatReferencesForPrompt(references)
                + "\n\nAnswer requirements:\n"
                + "1. Prefer the reference materials and do not invent facts outside them.\n"
                + "2. For factual medical guidance, add source indexes such as [1] or [1][2].\n"
                + "3. If a conclusion is not covered, say the references do not mention it directly.\n"
                + "4. Do not repeat the original reference text at the end of the answer.\n\n"
                + promptConfig.getMedicalDisclaimer();
    }

    private void sendReasoning(SseEmitter emitter, String text) {
        try {
            Map<String, String> event = new HashMap<>();
            event.put("type", "reasoning");
            event.put("text", text);
            emitter.send(SseEmitter.event().name("reasoning").data(objectMapper.writeValueAsString(event)));
        } catch (IOException | IllegalStateException e) {
            log.debug("Ignoring reasoning send failure after emitter termination: {}", e.getMessage());
        }
    }

    private void sendContent(SseEmitter emitter, String text) {
        try {
            Map<String, String> event = new HashMap<>();
            event.put("type", "content");
            event.put("text", text);
            emitter.send(SseEmitter.event().name("message").data(objectMapper.writeValueAsString(event)));
        } catch (IOException | IllegalStateException e) {
            log.debug("Ignoring content send failure after emitter termination: {}", e.getMessage());
        }
    }

    private void sendError(SseEmitter emitter, String message) {
        try {
            Map<String, String> event = new HashMap<>();
            event.put("type", "error");
            event.put("message", message);
            emitter.send(SseEmitter.event().name("error").data(objectMapper.writeValueAsString(event)));
        } catch (IOException | IllegalStateException e) {
            log.debug("Ignoring error send failure after emitter termination: {}", e.getMessage());
        }
    }

    private void finalizeSuccessfulResponse(SseEmitter emitter,
                                            AtomicReference<StreamLifecycle> lifecycle,
                                            String sessionId,
                                            Long userId,
                                            String modelKey,
                                            String question,
                                            String answer) {
        StreamLifecycle current = lifecycle.get();
        if (current == StreamLifecycle.ACTIVE) {
            if (!lifecycle.compareAndSet(StreamLifecycle.ACTIVE, StreamLifecycle.PERSISTING)) {
                return;
            }
        } else if (current == StreamLifecycle.COMPLETED) {
            if (!lifecycle.compareAndSet(StreamLifecycle.COMPLETED, StreamLifecycle.PERSISTING)) {
                return;
            }
        } else {
            return;
        }

        streamingPersistenceExecutor.execute(() -> persistAndFinalize(emitter, sessionId, userId, modelKey, question, answer));
    }

    void persistAndFinalize(SseEmitter emitter,
                            String sessionId,
                            Long userId,
                            String modelKey,
                            String question,
                            String answer) {
        try {
            persistChatCompletion(sessionId, userId, modelKey, question, answer);
            sendDoneEvent(emitter, sessionId, userId);
        } catch (Exception e) {
            log.warn("Failed to persist completed streaming chat. sessionId={}, userId={}, stage=completion-persist, message={}",
                    sessionId, userId, e.getMessage(), e);
            sendPersistenceError(emitter, sessionId);
        }
    }

    void sendDoneEvent(SseEmitter emitter, String sessionId, Long userId) {
        try {
            log.info("Streaming request completed successfully. sessionId={}, userId={}", sessionId, userId);
            Map<String, String> event = new HashMap<>();
            event.put("type", "done");
            event.put("sessionId", sessionId);
            emitter.send(SseEmitter.event().name("done").data(objectMapper.writeValueAsString(event)));
            log.debug("Done event sent for session {}", sessionId);
        } catch (IOException | IllegalStateException e) {
            log.debug("Ignoring done send failure after emitter termination: {}", e.getMessage());
        } finally {
            completeEmitter(emitter);
        }
    }

    void sendPersistenceError(SseEmitter emitter, String sessionId) {
        sendError(emitter, "The answer was generated, but saving this conversation failed. Please retry.");
        log.warn("Streaming response was not marked done because persistence failed. sessionId={}", sessionId);
        completeEmitter(emitter);
    }

    private void updateDailyUsage(Long userId) {
        try {
            LocalDate today = LocalDate.now();
            log.info("Updating daily usage for user {} on {}", userId, today);

            UserDailyUsage usage = new UserDailyUsage();
            usage.setUserId(userId);
            usage.setUsageDate(today);

            int result = userDailyUsageMapper.insertOrIncrement(usage);
            log.info("Updated daily usage for user {} on {}, affectedRows={}", userId, today, result);
        } catch (Exception e) {
            log.error("Failed to update daily usage for user {} on {}: {}", userId, LocalDate.now(), e.getMessage(), e);
        }
    }

    private void completeEmitter(SseEmitter emitter) {
        try {
            emitter.complete();
        } catch (IllegalStateException ignored) {
            log.debug("Emitter was already completed");
        }
    }

    private void disposeSubscription(AtomicReference<Disposable> subscriptionRef) {
        Disposable subscription = subscriptionRef.getAndSet(null);
        if (subscription != null && !subscription.isDisposed()) {
            subscription.dispose();
        }
    }

    private String resolveModelKey(String modelKey) {
        if (!hasText(modelKey)) {
            return aiModelProperties.getDefaultModel();
        }

        String normalized = modelKey.trim();
        if ("deepseek-chat".equals(normalized)) {
            return "deepseek-v4-flash";
        }
        if ("deepseek-reasoner".equals(normalized)) {
            return "deepseek-v4-pro";
        }
        return normalized;
    }

    private AiModelProperties.ModelConfig resolveModelConfig(String modelKey) {
        AiModelProperties.ModelConfig modelConfig = aiModelProperties.getModels().get(modelKey);
        if (modelConfig == null || !modelConfig.isEnabled()) {
            throw new IllegalArgumentException("Unsupported model: " + modelKey);
        }
        if (!modelConfig.isStreamSupported()) {
            throw new IllegalArgumentException("Model does not support streaming output: " + modelKey);
        }
        if (!hasText(modelConfig.getUrl())) {
            throw new IllegalArgumentException("Model URL is not configured: " + modelKey);
        }
        if (!hasText(modelConfig.getModelName())) {
            modelConfig.setModelName(modelKey);
        }
        return modelConfig;
    }

    private boolean hasText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private void appendFewShotMessages(List<Map<String, String>> messages, PromptConfigDTO promptConfig) {
        if (!fewShotEnabled || promptConfig == null || promptConfig.getFewShotExamples() == null) {
            return;
        }

        for (FewShotExampleDTO example : promptConfig.getFewShotExamples()) {
            if (example == null || !hasText(example.getUser()) || !hasText(example.getAssistant())) {
                continue;
            }
            messages.add(createMessage("user", example.getUser().trim()));
            messages.add(createMessage("assistant", example.getAssistant().trim()));
        }
    }

    private Map<String, String> createMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }
}
