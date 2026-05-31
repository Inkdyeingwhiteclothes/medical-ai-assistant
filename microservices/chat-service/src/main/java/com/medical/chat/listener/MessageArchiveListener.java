package com.medical.chat.listener;

import com.medical.chat.service.ChatArchiveService;
import com.medical.common.config.RabbitMQConfig;
import com.medical.common.event.MessageAddedEvent;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageArchiveListener {

    private final ChatArchiveService chatArchiveService;

    @RabbitListener(queues = RabbitMQConfig.CHAT_ARCHIVE_QUEUE)
    public void handleMessageAdded(MessageAddedEvent event,
                                   Channel channel,
                                   @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        try {
            chatArchiveService.archiveMessage(event);
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Failed to archive chat message. sessionId={}", event != null ? event.getSessionId() : null, e);
            try {
                channel.basicNack(tag, false, true);
            } catch (Exception nackError) {
                log.error("Failed to nack archive message", nackError);
            }
        }
    }
}
