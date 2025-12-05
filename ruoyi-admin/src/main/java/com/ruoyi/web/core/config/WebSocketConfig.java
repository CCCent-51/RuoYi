// File: com.ruoyi.web.core.config.WebSocketConfig.java
package com.ruoyi.web.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // 启用 STOMP 消息代理
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册握手路径 /ws/tracker，并启用 SockJS 兼容性
        registry.addEndpoint("/ws/tracker")
                .setAllowedOriginPatterns("http://localhost:1024", "http://127.0.0.1:1024", "*")

                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 配置应用发送前缀（客户端发送到服务器）
        config.setApplicationDestinationPrefixes("/app");
        // 配置消息代理前缀（服务器广播给客户端）
        config.enableSimpleBroker("/topic");
    }
}