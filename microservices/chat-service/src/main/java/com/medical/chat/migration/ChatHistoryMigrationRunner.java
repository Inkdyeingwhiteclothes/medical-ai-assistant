package com.medical.chat.migration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.chat.client.SessionServiceClient;
import com.medical.chat.client.dto.SessionImportRequest;
import com.medical.chat.client.dto.SessionMessageDto;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.mapper.ChatMessageMapper;
import com.medical.chat.mapper.ChatSessionMapper;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "chat.history.migration.enabled", havingValue = "true")
public class ChatHistoryMigrationRunner implements ApplicationRunner {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final SessionServiceClient sessionServiceClient;

    @Override
    public void run(ApplicationArguments args) {
        List<ChatSession> sessions = chatSessionMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                .orderByAsc(ChatSession::getCreateTime));
        if (sessions.isEmpty()) {
            log.info("No MySQL chat history found for MongoDB migration.");
            return;
        }

        int importedCount = 0;
        int skippedCount = 0;
        for (ChatSession session : sessions) {
            SessionImportRequest request = toImportRequest(session);
            Result<Void> result = sessionServiceClient.importSession(request);
            if (result != null && result.getCode() != null && result.getCode() == 200) {
                if ("session already exists".equals(result.getMessage())) {
                    skippedCount++;
                } else {
                    importedCount++;
                }
                continue;
            }

            throw new IllegalStateException("Failed to import session " + session.getSessionId()
                    + ": " + (result != null ? result.getMessage() : "null response"));
        }

        log.info("Completed MySQL -> MongoDB chat history migration. imported={}, skipped={}",
                importedCount, skippedCount);
    }

    private SessionImportRequest toImportRequest(ChatSession session) {
        SessionImportRequest request = new SessionImportRequest();
        request.setSessionId(session.getSessionId());
        request.setUserId(session.getUserId());
        request.setTitle(session.getTitle());
        request.setCreatedAt(session.getCreateTime());
        request.setUpdatedAt(session.getUpdateTime());
        request.setMessages(loadMessages(session.getSessionId()));
        return request;
    }

    private List<SessionMessageDto> loadMessages(String sessionId) {
        List<ChatMessage> messages = chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getCreateTime));
        List<SessionMessageDto> importedMessages = new ArrayList<>(messages.size());
        for (ChatMessage message : messages) {
            SessionMessageDto dto = new SessionMessageDto();
            dto.setRole(message.getRole());
            dto.setContent(message.getContent());
            dto.setTimestamp(message.getCreateTime());
            importedMessages.add(dto);
        }
        return importedMessages;
    }
}
