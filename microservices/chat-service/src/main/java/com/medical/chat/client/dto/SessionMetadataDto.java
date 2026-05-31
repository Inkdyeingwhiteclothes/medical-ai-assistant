package com.medical.chat.client.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SessionMetadataDto {
    private Integer totalMessages;
    private LocalDateTime lastMessageTime;
    private List<String> tags;
}
