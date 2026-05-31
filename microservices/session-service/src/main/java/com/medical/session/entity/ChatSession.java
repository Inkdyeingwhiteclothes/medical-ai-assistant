package com.medical.session.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "chat_sessions")
public class ChatSession {
    
    @Id
    private String id; // sessionId
    
    private Long userId;
    
    private String title;
    
    private List<Message> messages = new ArrayList<>();
    
    private Metadata metadata;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @Data
    public static class Message {
        private String role; // user / assistant
        private String content;
        private String reasoning; // AI思考过程
        private LocalDateTime timestamp;
    }
    
    @Data
    public static class Metadata {
        private Integer totalMessages = 0;
        private LocalDateTime lastMessageTime;
        private List<String> tags;
    }
}
