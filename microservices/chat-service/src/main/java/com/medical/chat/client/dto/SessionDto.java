package com.medical.chat.client.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class SessionDto {
    private String id;
    private Long userId;
    private String title;
    private List<SessionMessageDto> messages = new ArrayList<>();
    private SessionMetadataDto metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
