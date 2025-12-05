// File: com.ruoyi.web.core.config.WebSocketConfig.java
package com.ruoyi.web.core.config;

import com.ruoyi.web.core.config.interceptor.TrackerHandshakeInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // 启用 STOMP 消息代理
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private TrackerHandshakeInterceptor trackerHandshakeInterceptor; // 注入拦截器

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 配置应用发送前缀（客户端发送到服务器）
        config.setApplicationDestinationPrefixes("/app");
        // 配置消息代理前缀（服务器广播给客户端）
        config.enableSimpleBroker("/topic");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/tracker")
                .setAllowedOriginPatterns("*")
                .addInterceptors(trackerHandshakeInterceptor) // 🚨 关键：添加拦截器
                .withSockJS();
    }
}