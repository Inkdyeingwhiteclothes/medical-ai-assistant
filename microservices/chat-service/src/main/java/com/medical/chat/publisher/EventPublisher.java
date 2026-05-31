package com.medical.chat.publisher;

import com.medical.common.config.RabbitMQConfig;
import com.medical.common.event.MessageAddedEvent;
import com.medical.common.event.UsageRecordedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishMessageAdded(MessageAddedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EVENT_EXCHANGE,
                    RabbitMQConfig.MESSAGE_ADDED_KEY,
                    event
            );
            log.info("Published message.added event: sessionId={}, userId={}, role={}",
                    event.getSessionId(), event.getUserId(), event.getRole());
        } catch (Exception e) {
            log.error("Failed to publish message.added event: sessionId={}, userId={}, role={}",
                    event.getSessionId(), event.getUserId(), event.getRole(), e);
        }
    }

    public void publishUsageRecorded(UsageRecordedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EVENT_EXCHANGE,
                    RabbitMQConfig.USAGE_RECORDED_KEY,
                    event
            );
            log.info("Published usage.recorded event: sessionId={}, userId={}, action={}",
                    event.getSessionId(), event.getUserId(), event.getAction());
        } catch (Exception e) {
            log.error("Failed to publish usage.recorded event: sessionId={}, userId={}, action={}",
                    event.getSessionId(), event.getUserId(), event.getAction(), e);
        }
    }
}
