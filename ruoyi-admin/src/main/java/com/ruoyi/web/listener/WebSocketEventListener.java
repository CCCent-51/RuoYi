package com.ruoyi.web.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate; // 🚨 新增导入
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Objects;
import java.util.Date; // 用于生成时间戳

import static com.ruoyi.web.controller.endpoint.TrackerController.USER_STATE_PREFIX;
import static com.ruoyi.web.core.config.interceptor.TrackerHandshakeInterceptor.SESSION_ID_KEY;

@Component
public class WebSocketEventListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketEventListener.class);
    private static final String ACTIVE_SESSIONS_KEY = "TRACKER:ACTIVE_SESSIONS";

    @Autowired
    private RedisCache redisCache;

    // 🚨 核心：注入消息模板
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String businessSessionId = (String) headerAccessor.getSessionAttributes().get(SESSION_ID_KEY);

        // 使用 Spring WebSocket 内部的 Session ID
        String wsSessionId = headerAccessor.getSessionId();

        if (businessSessionId != null) {
            // 1. 🚨 核心修改：从 Redis 中读取该 Session 的最新 Page 信息
            String stateJson = redisCache.getCacheObject(USER_STATE_PREFIX + businessSessionId);
            String lastKnownPage = "N/A";

            if (stateJson != null) {
                try {
                    JsonNode payload = new ObjectMapper().readTree(stateJson);
                    lastKnownPage = payload.has("page") ? payload.get("page").asText() : "N/A";
                } catch (Exception e) {
                    log.error("解析 Redis 状态失败:", e);
                }
            }
            // 1. 核心清理操作：使用业务 ID 进行 Redis 清理
            redisCache.deleteCacheSetMember(ACTIVE_SESSIONS_KEY, businessSessionId);

            // 2. 🚨 核心优化：发送 Offline 事件通知前端
            sendOfflineNotification(businessSessionId, lastKnownPage);

        } else {
            log.warn("未知业务会话断开连接。WS Session ID: {}", wsSessionId);
        }
    }

    /**
     * 🚨 新增方法：发送离线通知给所有监控台
     * @param sessionId 离线的业务会话ID
     */
    private void sendOfflineNotification(String sessionId,String page) {
        try {
            String offlineMessage = String.format(
                    "{\"event\":\"Offline\",\"session_id\":\"%s\",\"page\":\"%s\",\"timestamp\":\"%s\"}", // 使用 Page 变量
                    sessionId,
                    page, // 传入实际的 Page
                    new Date().toInstant().toString()
            );

            // 广播给所有订阅 /topic/updates 的监控台
            messagingTemplate.convertAndSend("/topic/updates", offlineMessage);
            log.info("已发送离线通知给监控台，Session ID: {}", sessionId);

        } catch (Exception e) {
            log.error("发送离线通知失败，Session ID: {}", sessionId, e);
        }
    }
}