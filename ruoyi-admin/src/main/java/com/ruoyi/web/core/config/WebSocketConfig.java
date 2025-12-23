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
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private TrackerHandshakeInterceptor trackerHandshakeInterceptor; // 确保拦截器已定义为 @Component

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.setApplicationDestinationPrefixes("/app");
        config.enableSimpleBroker("/topic");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/tracker")
                .setAllowedOriginPatterns("*")
                .addInterceptors(trackerHandshakeInterceptor) // 🚨 拦截器必须在这里生效
                .withSockJS();
    }
}