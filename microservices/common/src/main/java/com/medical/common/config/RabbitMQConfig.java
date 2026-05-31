package com.medical.common.config;

public class RabbitMQConfig {
    
    // 交换机
    public static final String EVENT_EXCHANGE = "medical.event.exchange";
    
    // 队列
    public static final String SESSION_QUEUE = "medical.session.queue";
    public static final String ANALYTICS_QUEUE = "medical.analytics.queue";
    public static final String CHAT_ARCHIVE_QUEUE = "medical.chat.archive.queue";
    
    // 路由键
    public static final String SESSION_CREATED_KEY = "session.created";
    public static final String MESSAGE_ADDED_KEY = "message.added";
    public static final String USAGE_RECORDED_KEY = "usage.recorded";
    
    // 死信交换机
    public static final String DLX_EXCHANGE = "medical.dlx.exchange";
    public static final String DLX_QUEUE = "medical.dlx.queue";
}
