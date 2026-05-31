package com.medical.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionCreatedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String sessionId;
    private Long userId;
    private String title;
    private LocalDateTime createdAt;
}
