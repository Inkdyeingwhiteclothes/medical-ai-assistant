package com.medical.analytics.service;

import com.medical.analytics.entity.UsageRecord;
import com.medical.analytics.repository.UsageRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {
    
    private final UsageRecordRepository usageRecordRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 记录使用
     */
    public void recordUsage(Long userId, String sessionId, String action, Map<String, Object> details) {
        UsageRecord record = new UsageRecord();
        record.setId(UUID.randomUUID().toString());
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setAction(action);
        record.setDetails(details != null ? details : new HashMap<>());
        record.setTimestamp(LocalDateTime.now());
        
        usageRecordRepository.save(record);
        
        // 更新 Redis 计数器
        String dateKey = "usage:daily:" + userId + ":" + LocalDate.now();
        redisTemplate.opsForValue().increment(dateKey);
        redisTemplate.expire(dateKey, 90, TimeUnit.DAYS);
        
        log.info("记录使用: 用户={}, 会话={}, 动作={}", userId, sessionId, action);
    }
    
    /**
     * 获取每日统计
     */
    public Integer getDailyUsage(Long userId, LocalDate date) {
        String dateKey = "usage:daily:" + userId + ":" + date;
        Object count = redisTemplate.opsForValue().get(dateKey);
        
        if (count != null) {
            return ((Number) count).intValue();
        }
        
        // 如果缓存没有，从数据库统计
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        long dbCount = usageRecordRepository.countByUserIdAndTimestampBetween(userId, start, end);
        
        // 更新缓存
        if (dbCount > 0) {
            redisTemplate.opsForValue().set(dateKey, dbCount, 90, TimeUnit.DAYS);
        }
        
        return (int) dbCount;
    }
    
    /**
     * 获取时间范围内的使用记录
     */
    public List<UsageRecord> getUsageInRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return usageRecordRepository.findUsageInRange(userId, start, end);
    }

    public List<Map<String, Object>> getDailyUsageSeries(Long userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        Map<LocalDate, Long> grouped = usageRecordRepository.findUsageInRange(userId, start, end).stream()
                .filter(record -> record.getTimestamp() != null)
                .collect(Collectors.groupingBy(
                        record -> record.getTimestamp().toLocalDate(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.naturalOrder()))
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("date", entry.getKey().toString());
                    item.put("count", entry.getValue().intValue());
                    return item;
                })
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    /**
     * 获取用户统计摘要
     */
    public Map<String, Object> getUserSummary(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        LocalDate monthAgo = today.minusDays(30);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("todayUsage", getDailyUsage(userId, today));
        summary.put("weekUsage", getUsageCount(userId, weekAgo, today));
        summary.put("monthUsage", getUsageCount(userId, monthAgo, today));
        
        return summary;
    }
    
    private int getUsageCount(Long userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        return (int) usageRecordRepository.countByUserIdAndTimestampBetween(userId, start, end);
    }
}
