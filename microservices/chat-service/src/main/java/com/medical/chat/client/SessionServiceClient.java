package com.medical.chat.client;

import com.medical.chat.client.dto.AddSessionMessageRequest;
import com.medical.chat.client.dto.SessionCreateResponse;
import com.medical.chat.client.dto.SessionDto;
import com.medical.chat.client.dto.SessionImportRequest;
import com.medical.chat.client.dto.SessionMessageDto;
import com.medical.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "session-service")
public interface SessionServiceClient {

    @PostMapping("/session/create")
    Result<SessionCreateResponse> createSession(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(value = "title", required = false) String title
    );

    @GetMapping("/session/list")
    Result<List<SessionDto>> getUserSessions(@RequestHeader("X-User-Id") Long userId);

    @GetMapping("/session/{sessionId}")
    Result<SessionDto> getSession(@PathVariable("sessionId") String sessionId);

    @GetMapping("/session/{sessionId}/messages")
    Result<List<SessionMessageDto>> getMessages(@PathVariable("sessionId") String sessionId);

    @PostMapping("/session/{sessionId}/message")
    Result<Void> addMessage(
            @PathVariable("sessionId") String sessionId,
            @RequestBody AddSessionMessageRequest request
    );

    @GetMapping("/session/{sessionId}/context")
    Result<List<SessionMessageDto>> getContext(
            @PathVariable("sessionId") String sessionId,
            @RequestParam("maxTurns") int maxTurns
    );

    @DeleteMapping("/session/{sessionId}")
    Result<Void> deleteSession(
            @PathVariable("sessionId") String sessionId,
            @RequestHeader("X-User-Id") Long userId
    );

    @PostMapping("/session/import")
    Result<Void> importSession(@RequestBody SessionImportRequest request);
}
