package com.ruoyi.web.listener;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.RedisConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.web.controller.endpoint.TrackerController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate; // 🚨 新增导入
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date; // 用于生成时间戳
import java.util.Collection;
import java.time.Instant;

import static com.ruoyi.common.constant.RedisConstants.ACTIVE_SESSIONS_KEY;
import static com.ruoyi.common.constant.RedisConstants.USER_STATE_PREFIX;
import static com.ruoyi.common.constant.WebSocketConstants.SESSION_ID_KEY;
import static com.ruoyi.web.controller.endpoint.ChatController.REDIS_GROUP_MESSAGES_KEY;
import static com.ruoyi.web.controller.endpoint.ChatController.GROUP_CHAT_TOPIC;

@Component
public class WebSocketEventListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired
    private RedisCache redisCache;

    // 🚨 核心：注入消息模板
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private TrackerController trackerController;

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String businessSessionId = (String) headerAccessor.getSessionAttributes().get(SESSION_ID_KEY);

        // 🚨 过滤掉监控台和空 ID
        if (businessSessionId == null || "MONITOR_CONSOLE".equals(businessSessionId) || businessSessionId.startsWith("ADMIN-")) {
            log.debug("监控台连接正常关闭");
            return;
        }

        // 1. 🚨 核心修改：从 Redis 中读取该 Session 的最新 Page 信息
        Object cacheObject = redisCache.getCacheObject(USER_STATE_PREFIX + businessSessionId);
        String stateJson = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), String.class);
        String lastKnownPage = "N/A";

        if (stateJson != null) {
            try {
                JSONObject payload = JSONObject.parseObject(stateJson, JSONObject.class);
                lastKnownPage = payload.containsKey("page") ? payload.getString("page") : "N/A";
            } catch (Exception e) {
                log.error("解析 Redis 状态失败:", e);
            }
        }
        // 1. 核心清理操作：使用业务 ID 进行 Redis 清理
            redisCache.deleteCacheSetMember(ACTIVE_SESSIONS_KEY, businessSessionId);

            // 2. 🚨 核心优化：发送 Offline 事件通知前端
            sendOfflineNotification(businessSessionId, lastKnownPage);

            // 3. 检查在线用户数量，如果为0则清理聊天记录
            checkAndClearChatMessages();

    }

    /**
     * 🚨 新增方法：发送离线通知给所有监控台
     * @param sessionId 离线的业务会话ID
     */
    private void sendOfflineNotification(String sessionId,String page) {
        try {

            Object state = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId);
            JSONObject currentState;
            if (state != null) {
                currentState = JSONObject.parseObject(state.toString());
                currentState.put("isOffline", true);
                redisCache.setCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId, currentState);
                // 广播给所有订阅 /topic/updates 的监控台
                messagingTemplate.convertAndSend("/topic/updates", currentState);
            }

            trackerController.handleOnlineStatsRequest();
            log.info("已发送离线通知给监控台，Session ID: {}", sessionId);
        } catch (Exception e) {
            log.error("发送离线通知失败，Session ID: {}", sessionId, e);
        }
    }

    /**
     * 检查在线用户数量，如果为0则清理聊天记录
     */
    private void checkAndClearChatMessages() {
        try {
            // 获取在线用户列表
            Collection<String> keys = redisCache.keys("login_tokens:*");
            int onlineUserCount = keys != null ? keys.size() : 0;
            
            // 如果没有在线用户，清理聊天记录
            if (onlineUserCount == 0) {
                // 删除Redis中的聊天记录
                redisCache.deleteObject(REDIS_GROUP_MESSAGES_KEY);
                log.info("清理聊天记录成功，因为没有在线用户");

                // 广播清理消息给所有客户端
                JSONObject clearMessage = new JSONObject();
                clearMessage.put("type", "messages_cleared");
                clearMessage.put("reason", "没有在线用户");
                clearMessage.put("timestamp", Instant.now().toString());
                messagingTemplate.convertAndSend(GROUP_CHAT_TOPIC, clearMessage);
            }
        } catch (Exception e) {
            log.error("检查和清理聊天记录失败: {}", e.getMessage(), e);
        }
    }
}