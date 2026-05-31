package com.medical.analytics.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Document(collection = "usage_records")
public class UsageRecord {
    
    @Id
    private String id;
    
    private Long userId;
    
    private String sessionId;
    
    private String action; // "question", "answer", "chat"
    
    private Map<String, Object> details;
    
    private LocalDateTime timestamp;
}
