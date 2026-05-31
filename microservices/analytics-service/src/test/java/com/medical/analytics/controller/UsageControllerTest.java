package com.medical.analytics.controller;

import com.medical.analytics.service.AnalyticsService;
import com.medical.common.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsageControllerTest {

    private AnalyticsService analyticsService;
    private UsageController usageController;

    @BeforeEach
    void setUp() {
        analyticsService = mock(AnalyticsService.class);
        usageController = new UsageController(analyticsService);
    }

    @Test
    void shouldReturnDailySeriesForAuthenticatedUser() {
        Map<String, Object> item = new HashMap<>();
        item.put("date", "2026-05-01");
        item.put("count", 3);
        when(analyticsService.getDailyUsageSeries(6L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 7)))
                .thenReturn(Collections.singletonList(item));

        Result<List<Map<String, Object>>> result = usageController.getDailyUsage(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 7),
                6L
        );

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());
        assertEquals("2026-05-01", result.getData().get(0).get("date"));
        assertEquals(3, result.getData().get(0).get("count"));
        verify(analyticsService).getDailyUsageSeries(6L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 7));
    }

    @Test
    void shouldRejectRangeWhenStartDateIsAfterEndDate() {
        Result<List<Map<String, Object>>> result = usageController.getDailyUsage(
                LocalDate.of(2026, 5, 8),
                LocalDate.of(2026, 5, 1),
                6L
        );

        assertEquals(500, result.getCode());
        assertEquals("开始日期不能晚于结束日期", result.getMessage());
    }

    @Test
    void shouldRejectAnonymousRequests() {
        Result<List<Map<String, Object>>> result = usageController.getDailyUsage(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 7),
                null
        );

        assertEquals(500, result.getCode());
        assertEquals("用户未登录", result.getMessage());
    }
}
