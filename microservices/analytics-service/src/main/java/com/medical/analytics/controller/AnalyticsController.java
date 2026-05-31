package com.medical.analytics.controller;

import com.medical.analytics.entity.UsageRecord;
import com.medical.analytics.service.AnalyticsService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    @PostMapping("/record")
    public Result<Void> recordUsage(
            @RequestParam Long userId,
            @RequestParam String sessionId,
            @RequestParam String action,
            @RequestBody(required = false) Map<String, Object> details) {
        analyticsService.recordUsage(userId, sessionId, action, details);
        return Result.success();
    }
    
    @GetMapping("/daily")
    public Result<Integer> getDailyUsage(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Integer count = analyticsService.getDailyUsage(userId, date);
        return Result.success(count);
    }
    
    @GetMapping("/range")
    public Result<List<UsageRecord>> getUsageInRange(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<UsageRecord> records = analyticsService.getUsageInRange(userId, start, end);
        return Result.success(records);
    }
    
    @GetMapping("/summary")
    public Result<Map<String, Object>> getUserSummary(@RequestParam Long userId) {
        Map<String, Object> summary = analyticsService.getUserSummary(userId);
        return Result.success(summary);
    }
}
