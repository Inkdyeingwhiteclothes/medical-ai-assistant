package com.medical.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsageRecordedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    private String sessionId;
    private String action;
    private Map<String, Object> details;
    private LocalDateTime timestamp;
}
