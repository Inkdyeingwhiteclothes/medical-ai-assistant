package com.medical.analytics.service;

import com.medical.analytics.entity.UsageRecord;
import com.medical.analytics.repository.UsageRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AnalyticsServiceTest {

    private UsageRecordRepository usageRecordRepository;
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        usageRecordRepository = mock(UsageRecordRepository.class);
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        analyticsService = new AnalyticsService(usageRecordRepository, redisTemplate);
    }

    @Test
    void shouldAggregateUsageRecordsIntoAscendingDailySeries() {
        UsageRecord dayOneFirst = usageRecord(1L, LocalDateTime.of(2026, 5, 1, 9, 0));
        UsageRecord dayOneSecond = usageRecord(1L, LocalDateTime.of(2026, 5, 1, 18, 30));
        UsageRecord dayTwo = usageRecord(1L, LocalDateTime.of(2026, 5, 2, 8, 15));

        when(usageRecordRepository.findUsageInRange(
                eq(1L),
                eq(LocalDate.of(2026, 5, 1).atStartOfDay()),
                eq(LocalDate.of(2026, 5, 2).atTime(23, 59, 59, 999999999))
        )).thenReturn(Arrays.asList(dayTwo, dayOneFirst, dayOneSecond));

        List<Map<String, Object>> result = analyticsService.getDailyUsageSeries(
                1L,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 2)
        );

        assertEquals(2, result.size());
        assertEquals("2026-05-01", result.get(0).get("date"));
        assertEquals(2, result.get(0).get("count"));
        assertEquals("2026-05-02", result.get(1).get("date"));
        assertEquals(1, result.get(1).get("count"));
    }

    @Test
    void shouldReturnEmptySeriesWhenNoUsageRecordsExist() {
        when(usageRecordRepository.findUsageInRange(
                eq(9L),
                eq(LocalDate.of(2026, 5, 3).atStartOfDay()),
                eq(LocalDate.of(2026, 5, 4).atTime(23, 59, 59, 999999999))
        )).thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = analyticsService.getDailyUsageSeries(
                9L,
                LocalDate.of(2026, 5, 3),
                LocalDate.of(2026, 5, 4)
        );

        assertEquals(Collections.emptyList(), result);
    }

    private UsageRecord usageRecord(Long userId, LocalDateTime timestamp) {
        UsageRecord record = new UsageRecord();
        record.setUserId(userId);
        record.setTimestamp(timestamp);
        return record;
    }
}
