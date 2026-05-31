package com.medical.chat.client;

import com.medical.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "analytics-service")
public interface AnalyticsServiceClient {
    
    @PostMapping("/analytics/record")
    Result<Void> recordUsage(
        @RequestParam("userId") Long userId,
        @RequestParam("sessionId") String sessionId,
        @RequestParam("action") String action,
        @RequestBody Map<String, Object> details
    );
}
