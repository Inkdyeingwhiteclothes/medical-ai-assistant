package com.medical.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 限流过滤器
 * 使用 Redis 实现分布式限流
 */
@Slf4j
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {
    
    @Autowired
    private ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
    
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        
        if (userId != null) {
            String key = "rate:limit:" + userId;
            
            return reactiveRedisTemplate.opsForValue()
                .increment(key)
                .flatMap(count -> {
                    if (count == 1) {
                        // 第一次访问，设置过期时间
                        return reactiveRedisTemplate.expire(key, Duration.ofMinutes(1))
                            .then(checkLimit(exchange, chain, count));
                    } else {
                        return checkLimit(exchange, chain, count);
                    }
                });
        }
        
        return chain.filter(exchange);
    }
    
    private Mono<Void> checkLimit(ServerWebExchange exchange, GatewayFilterChain chain, Long count) {
        if (count > MAX_REQUESTS_PER_MINUTE) {
            log.warn("用户请求超过限流阈值: {}", count);
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }
    
    @Override
    public int getOrder() {
        return -100; // 优先级高，先执行
    }
}
