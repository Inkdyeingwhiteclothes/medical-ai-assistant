package com.medical.chat.client.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionCreateResponse {
    private String sessionId;
    private String title;
    private LocalDateTime createdAt;
}
