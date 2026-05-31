package com.medical.session.controller;

import com.medical.common.result.Result;
import com.medical.session.dto.AddSessionMessageRequest;
import com.medical.session.dto.SessionImportRequest;
import com.medical.session.entity.ChatSession;
import com.medical.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/session")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping("/create")
    public Result<Map<String, Object>> createSession(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String title) {
        ChatSession session = sessionService.createSession(userId, title);

        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId());
        data.put("title", session.getTitle());
        data.put("createdAt", session.getCreatedAt());
        return Result.success(data);
    }

    @GetMapping("/list")
    public Result<List<ChatSession>> getUserSessions(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(sessionService.getUserSessions(userId));
    }

    @GetMapping("/{sessionId}")
    public Result<ChatSession> getSession(@PathVariable String sessionId) {
        ChatSession session = sessionService.getSession(sessionId);
        return session != null ? Result.success(session) : Result.error("Session not found");
    }

    @GetMapping("/{sessionId}/messages")
    public Result<List<ChatSession.Message>> getMessages(@PathVariable String sessionId) {
        return Result.success(sessionService.getSessionMessages(sessionId));
    }

    @PostMapping("/{sessionId}/message")
    public Result<Void> addMessage(
            @PathVariable String sessionId,
            @RequestBody(required = false) AddSessionMessageRequest request,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String reasoning) {
        String resolvedRole = request != null && request.getRole() != null ? request.getRole() : role;
        String resolvedContent = request != null && request.getContent() != null ? request.getContent() : content;
        String resolvedReasoning = request != null && request.getReasoning() != null ? request.getReasoning() : reasoning;
        sessionService.addMessage(sessionId, resolvedRole, resolvedContent, resolvedReasoning);
        return Result.success();
    }

    @GetMapping("/{sessionId}/context")
    public Result<List<ChatSession.Message>> getContext(
            @PathVariable String sessionId,
            @RequestParam(defaultValue = "5") int maxTurns) {
        return Result.success(sessionService.getSessionContext(sessionId, maxTurns));
    }

    @DeleteMapping("/{sessionId}")
    public Result<Void> deleteSession(
            @PathVariable String sessionId,
            @RequestHeader("X-User-Id") Long userId) {
        sessionService.deleteSession(sessionId, userId);
        return Result.success();
    }

    @PostMapping("/import")
    public Result<Void> importSession(@RequestBody SessionImportRequest request) {
        boolean imported = sessionService.importSession(request);
        return imported ? Result.success() : Result.success("session already exists");
    }
}
