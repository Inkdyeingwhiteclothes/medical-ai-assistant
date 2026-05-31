package com.medical.session.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class SessionImportRequest {
    private String sessionId;
    private Long userId;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SessionMessage> messages = new ArrayList<>();

    @Data
    public static class SessionMessage {
        private String role;
        private String content;
        private String reasoning;
        private LocalDateTime timestamp;
    }
}
