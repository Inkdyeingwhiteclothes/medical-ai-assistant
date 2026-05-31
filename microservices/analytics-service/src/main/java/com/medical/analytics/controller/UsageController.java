package com.medical.analytics.controller;

import com.medical.analytics.service.AnalyticsService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usage")
@RequiredArgsConstructor
public class UsageController {

    private final AnalyticsService analyticsService;

    @GetMapping("/daily")
    public Result<List<Map<String, Object>>> getDailyUsage(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {

        if (userId == null) {
            return Result.error("用户未登录");
        }
        if (start == null || end == null) {
            return Result.error("开始日期和结束日期不能为空");
        }
        if (start.isAfter(end)) {
            return Result.error("开始日期不能晚于结束日期");
        }

        try {
            return Result.success(analyticsService.getDailyUsageSeries(userId, start, end));
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
