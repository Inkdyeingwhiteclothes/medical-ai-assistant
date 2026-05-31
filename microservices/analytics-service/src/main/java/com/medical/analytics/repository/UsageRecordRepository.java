package com.medical.analytics.repository;

import com.medical.analytics.entity.UsageRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface UsageRecordRepository extends MongoRepository<UsageRecord, String> {
    
    List<UsageRecord> findByUserIdAndTimestampBetween(Long userId, LocalDateTime start, LocalDateTime end);
    
    @Query("{ 'userId': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } }")
    List<UsageRecord> findUsageInRange(Long userId, LocalDateTime start, LocalDateTime end);
    
    long countByUserIdAndTimestampBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
