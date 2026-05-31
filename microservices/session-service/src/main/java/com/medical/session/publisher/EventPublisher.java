package com.medical.session.publisher;

import com.medical.common.config.RabbitMQConfig;
import com.medical.common.event.MessageAddedEvent;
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
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EVENT_EXCHANGE,
                RabbitMQConfig.MESSAGE_ADDED_KEY,
                event
        );
        log.info("Published message.added event from session-service. sessionId={}, role={}",
                event.getSessionId(), event.getRole());
    }
}
