package com.medical.session.repository;

import com.medical.session.entity.ChatSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface ChatSessionRepository extends MongoRepository<ChatSession, String> {
    
    List<ChatSession> findByUserIdOrderByUpdatedAtDesc(Long userId);
    
    @Query("{ 'userId': ?0, 'updatedAt': { $gte: ?1 } }")
    List<ChatSession> findRecentSessions(Long userId, LocalDateTime since);
    
    long countByUserId(Long userId);
}
