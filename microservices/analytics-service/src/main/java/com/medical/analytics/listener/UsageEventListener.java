package com.medical.analytics.listener;

import com.medical.common.config.RabbitMQConfig;
import com.medical.common.event.UsageRecordedEvent;
import com.medical.analytics.service.AnalyticsService;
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
public class UsageEventListener {
    
    private final AnalyticsService analyticsService;
    
    @RabbitListener(queues = RabbitMQConfig.ANALYTICS_QUEUE)
    public void handleUsageRecorded(UsageRecordedEvent event,
                                   Channel channel,
                                   @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        try {
            log.info("收到使用记录事件: userId={}, action={}", 
                event.getUserId(), event.getAction());
            
            analyticsService.recordUsage(
                event.getUserId(),
                event.getSessionId(),
                event.getAction(),
                event.getDetails()
            );
            
            // 手动确认
            channel.basicAck(tag, false);
            log.info("使用记录处理成功: userId={}", event.getUserId());
            
        } catch (Exception e) {
            log.error("处理使用记录事件失败", e);
            try {
                // 拒绝消息，重新入队
                channel.basicNack(tag, false, true);
            } catch (Exception ex) {
                log.error("拒绝消息失败", ex);
            }
        }
    }
}
