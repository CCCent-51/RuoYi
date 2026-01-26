package com.ruoyi.web.core.config;

import com.ruoyi.common.constant.LicenseConstants;
import com.ruoyi.common.utils.aes.AESUtil;
import com.ruoyi.web.core.config.interceptor.TrackerHandshakeInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.converter.MessageConverter;
import org.springframework.messaging.converter.StringMessageConverter;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private TrackerHandshakeInterceptor trackerHandshakeInterceptor;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/user");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");

        // 🚨 第一道防线：Broker 级别拦截（拦截所有发往订阅者的 MESSAGE 帧）
        config.configureBrokerChannel().interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                // 只有发送给客户端的消息才处理
                if (accessor != null && StompCommand.MESSAGE.equals(accessor.getCommand())) {
                    Object rawPayload = message.getPayload();
                    String payload = getPayloadString(rawPayload);

                    // 匹配明文 JSON
                    if (payload.startsWith("{") || payload.startsWith("[")) {
                        try {
                            // 1. 加密
                            String encrypted = AESUtil.encrypt(payload, LicenseConstants.CLIENT_SIDE_AES_KEY);
                            byte[] encryptedBytes = encrypted.getBytes(StandardCharsets.UTF_8);

                            // 2. 关键：使用 MessageBuilder 从原消息克隆，只修改 Payload
                            // 这会保留所有内部的 SessionId 和路由信息
                            return MessageBuilder.withPayload(encryptedBytes)
                                    .copyHeaders(message.getHeaders())
                                    .setHeader("content-type", "application/json")
                                    .setHeader("content-length", encryptedBytes.length) // 更新长度
                                    .build();
                        } catch (Exception e) {
                            return message;
                        }
                    }
                }
                return message;
            }
        });
    }

    @Override
    public boolean configureMessageConverters(List<MessageConverter> messageConverters) {
        // 针对已经在业务层转成 String 的消息
        StringMessageConverter stringCrypto = new StringMessageConverter() {
            @Override
            protected Object convertToInternal(Object payload, MessageHeaders headers, Object conversionHint) {
                String str = (String) payload;
                if (str != null && (str.startsWith("{") || str.startsWith("["))) {
                    try {
                        return AESUtil.encrypt(str, LicenseConstants.CLIENT_SIDE_AES_KEY);
                    } catch (Exception e) { return str; }
                }
                return super.convertToInternal(payload, headers, conversionHint);
            }
        };

        // 针对发送 POJO 对象的消息
        MappingJackson2MessageConverter jacksonCrypto = new MappingJackson2MessageConverter() {
            @Override
            protected Object convertToInternal(Object payload, MessageHeaders headers, Object conversionHint) {
                byte[] bytes = (byte[]) super.convertToInternal(payload, headers, conversionHint);
                if (bytes == null) return null;
                try {
                    String encrypted = AESUtil.encrypt(new String(bytes, StandardCharsets.UTF_8), LicenseConstants.CLIENT_SIDE_AES_KEY);
                    return encrypted.getBytes(StandardCharsets.UTF_8);
                } catch (Exception e) { return bytes; }
            }
        };

        messageConverters.add(0, stringCrypto);
        messageConverters.add(1, jacksonCrypto);
        return false;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/tracker").setAllowedOriginPatterns("*").addInterceptors(trackerHandshakeInterceptor).withSockJS();
        registry.addEndpoint("/ws/chat").setAllowedOriginPatterns("*").withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // 🚨 入站解密（前端 -> 后端）
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor != null && StompCommand.SEND.equals(accessor.getCommand())) {
                    String payload = getPayloadString(message.getPayload());
                    if (!payload.isEmpty() && !payload.startsWith("{")) {
                        try {
                            String decrypted = AESUtil.decrypt(payload.replace("\"", ""), LicenseConstants.CLIENT_SIDE_AES_KEY);
                            return MessageBuilder.createMessage(decrypted.getBytes(StandardCharsets.UTF_8), message.getHeaders());
                        } catch (Exception e) { }
                    }
                }
                return message;
            }
        });
    }

    private String getPayloadString(Object payload) {
        if (payload instanceof byte[]) return new String((byte[]) payload, StandardCharsets.UTF_8);
        return payload != null ? payload.toString() : "";
    }
}