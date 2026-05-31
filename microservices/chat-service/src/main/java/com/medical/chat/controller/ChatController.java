package com.medical.chat.controller;

import com.medical.chat.config.AiModelProperties;
import com.medical.chat.dto.ChatRequestDTO;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.entity.UserDailyUsage;
import com.medical.chat.mapper.UserDailyUsageMapper;
import com.medical.chat.service.ChatEventService;
import com.medical.chat.service.ChatService;
import com.medical.chat.service.ChatSessionService;
import com.medical.chat.service.ChatStreamingService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final ChatEventService chatEventService;
    private final ChatSessionService chatSessionService;
    private final ChatStreamingService chatStreamingService;
    private final UserDailyUsageMapper userDailyUsageMapper;
    private final AiModelProperties aiModelProperties;

    @Value("${chat.stream.timeout-ms:300000}")
    private long streamTimeoutMs;

    @PostMapping("/question")
    public Result<Map<String, String>> chat(
            @Validated @RequestBody ChatRequestDTO chatRequestDTO,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        try {
            String sessionId = normalizeSessionId(chatRequestDTO.getSessionId());

            if (sessionId == null) {
                ChatSession session = chatSessionService.createSession(userId, null);
                sessionId = session.getSessionId();
            } else if (!chatSessionService.isSessionOwnedByUser(sessionId, userId)) {
                return Result.error("无权访问该会话");
            }

            String question = chatRequestDTO.getQuestion();
            String metadataFilter = resolveMetadataFilter(chatRequestDTO.getMetadataFilter(), userRole);
            String answer = chatService.sendQuestion(
                    question,
                    sessionId,
                    chatRequestDTO.getModel(),
                    metadataFilter
            );
            String resolvedModelKey = resolveModelKey(chatRequestDTO.getModel());

            chatSessionService.addMessage(sessionId, "user", question);
            chatSessionService.addMessage(sessionId, "assistant", answer);
            updateDailyUsage(userId);
            chatEventService.publishUsageRecorded(userId, sessionId, resolvedModelKey, false, question, answer);

            Map<String, String> data = new HashMap<>();
            data.put("answer", answer);
            data.put("sessionId", sessionId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping(value = "/question/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(
            @Validated @RequestBody ChatRequestDTO chatRequestDTO,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        String sessionId = normalizeSessionId(chatRequestDTO.getSessionId());

        if (sessionId == null) {
            ChatSession session = chatSessionService.createSession(userId, null);
            sessionId = session.getSessionId();
        } else if (!chatSessionService.isSessionOwnedByUser(sessionId, userId)) {
            SseEmitter errorEmitter = new SseEmitter(30_000L);
            try {
                errorEmitter.send(SseEmitter.event()
                        .name("error")
                        .data("{\"type\":\"error\",\"message\":\"无权访问该会话\"}"));
                errorEmitter.complete();
            } catch (Exception ignored) {
            }
            return errorEmitter;
        }

        String question = chatRequestDTO.getQuestion();
        String metadataFilter = resolveMetadataFilter(chatRequestDTO.getMetadataFilter(), userRole);
        SseEmitter emitter = new SseEmitter(streamTimeoutMs);
        chatStreamingService.streamQuestion(
                question,
                sessionId,
                userId,
                chatRequestDTO.getModel(),
                metadataFilter,
                emitter
        );
        return emitter;
    }

    @GetMapping("/models")
    public Result<List<Map<String, Object>>> getModels() {
        List<Map<String, Object>> result = aiModelProperties.getModels().entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue().isEnabled())
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("key", entry.getKey());
                    item.put("label", entry.getValue().getLabel() != null ? entry.getValue().getLabel() : entry.getKey());
                    item.put("streamSupported", entry.getValue().isStreamSupported());
                    item.put("default", entry.getKey().equals(aiModelProperties.getDefaultModel()));
                    return item;
                })
                .collect(Collectors.toList());
        return Result.success(result);
    }

    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> getSessions(@RequestHeader("X-User-Id") Long userId) {
        try {
            List<ChatSession> sessions = chatSessionService.getUserSessions(userId);
            List<Map<String, Object>> result = sessions.stream().map(session -> {
                Map<String, Object> map = new HashMap<>();
                map.put("sessionId", session.getSessionId());
                map.put("title", session.getTitle());
                map.put("createTime", session.getCreateTime());
                map.put("updateTime", session.getUpdateTime());
                map.put("lastMessageTime", session.getUpdateTime());
                return map;
            }).collect(Collectors.toList());
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/sessions")
    public Result<Map<String, Object>> createSession(@RequestHeader("X-User-Id") Long userId) {
        try {
            ChatSession session = chatSessionService.createSession(userId, null);
            Map<String, Object> data = new HashMap<>();
            data.put("sessionId", session.getSessionId());
            data.put("title", session.getTitle());
            data.put("createTime", session.getCreateTime());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(
            @PathVariable String sessionId,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            String normalizedSessionId = normalizeSessionId(sessionId);
            if (normalizedSessionId == null) {
                return Result.error("会话不存在");
            }
            chatSessionService.deleteSession(normalizedSessionId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<Map<String, Object>>> getSessionMessages(
            @PathVariable String sessionId,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            String normalizedSessionId = normalizeSessionId(sessionId);
            if (normalizedSessionId == null) {
                return Result.success(Collections.emptyList());
            }
            if (!chatSessionService.isSessionOwnedByUser(normalizedSessionId, userId)) {
                return Result.error("无权访问该会话");
            }
            List<ChatMessage> messages = chatSessionService.getSessionMessages(normalizedSessionId);
            List<Map<String, Object>> result = messages.stream().map(message -> {
                Map<String, Object> map = new HashMap<>();
                map.put("role", message.getRole());
                map.put("content", message.getContent());
                map.put("createTime", message.getCreateTime());
                return map;
            }).collect(Collectors.toList());
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private void updateDailyUsage(Long userId) {
        try {
            LocalDate today = LocalDate.now();
            log.info("开始更新用户 {} 的使用统计，日期: {}", userId, today);

            UserDailyUsage usage = new UserDailyUsage();
            usage.setUserId(userId);
            usage.setUsageDate(today);

            int result = userDailyUsageMapper.insertOrIncrement(usage);
            log.info("更新用户 {} 的使用统计成功，日期: {}，影响行数: {}", userId, today, result);
        } catch (Exception e) {
            log.error("更新用户 {} 的使用统计失败，日期: {}，错误: {}", userId, LocalDate.now(), e.getMessage(), e);
        }
    }

    private String resolveModelKey(String modelKey) {
        if (modelKey == null || modelKey.trim().isEmpty()) {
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

    private String resolveMetadataFilter(String metadataFilter, String userRole) {
        if (metadataFilter == null || metadataFilter.trim().isEmpty()) {
            return null;
        }

        if ("ADMIN".equalsIgnoreCase(userRole)) {
            return metadataFilter;
        }

        log.warn("Non-admin user attempted to use metadataFilter. role={}", userRole);
        return null;
    }

    private String normalizeSessionId(String sessionId) {
        if (sessionId == null) {
            return null;
        }

        String normalized = sessionId.trim();
        if (normalized.isEmpty()
                || "undefined".equalsIgnoreCase(normalized)
                || "null".equalsIgnoreCase(normalized)) {
            return null;
        }

        return normalized;
    }
}
