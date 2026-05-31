package com.medical.chat.client.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionMessageDto {
    private String role;
    private String content;
    private String reasoning;
    private LocalDateTime timestamp;
}
