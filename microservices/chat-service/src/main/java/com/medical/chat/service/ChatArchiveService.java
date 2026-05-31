package com.medical.chat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.chat.entity.ChatMessage;
import com.medical.chat.entity.ChatSession;
import com.medical.chat.mapper.ChatMessageMapper;
import com.medical.chat.mapper.ChatSessionMapper;
import com.medical.common.event.MessageAddedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatArchiveService {

    private static final String DEFAULT_SESSION_TITLE = "新会话";

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;

    @Transactional
    public void archiveMessage(MessageAddedEvent event) {
        if (event == null || event.getSessionId() == null || event.getSessionId().trim().isEmpty()) {
            throw new IllegalArgumentException("MessageAddedEvent.sessionId must not be blank");
        }
//获取或创建会话
        ChatSession session = chatSessionMapper.selectById(event.getSessionId());
        LocalDateTime eventTime = event.getTimestamp() != null ? event.getTimestamp() : LocalDateTime.now();
        if (session == null) {
            session = ChatSession.builder()
                    .sessionId(event.getSessionId())
                    .userId(event.getUserId())
                    .title(DEFAULT_SESSION_TITLE)
                    .createTime(eventTime)
                    .updateTime(eventTime)
                    .build();
            chatSessionMapper.insert(session);
        }

        ChatMessage message = ChatMessage.builder()
                .sessionId(event.getSessionId())
                .role(event.getRole())
                .content(event.getContent())
                .createTime(eventTime)
                .build();
        chatMessageMapper.insert(message);
//更新会话标题,仅为默认值
        session.setUpdateTime(eventTime);
        if ("user".equals(event.getRole())
                && session.getTitle() != null
                && DEFAULT_SESSION_TITLE.equals(session.getTitle())
                && event.getContent() != null) {
            String content = event.getContent();
            session.setTitle(content.length() > 20 ? content.substring(0, 20) + "..." : content);
        }
        chatSessionMapper.updateById(session);

        log.info("Archived chat message to MySQL. sessionId={}, role={}", event.getSessionId(), event.getRole());
    }

    @Transactional
    public void deleteSessionArchive(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return;
        }

        LambdaQueryWrapper<ChatMessage> messageWrapper = new LambdaQueryWrapper<>();
        messageWrapper.eq(ChatMessage::getSessionId, sessionId);
        chatMessageMapper.delete(messageWrapper);
        chatSessionMapper.deleteById(sessionId);
        log.info("Deleted chat archive from MySQL. sessionId={}", sessionId);
    }
}
