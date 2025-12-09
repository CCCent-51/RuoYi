package com.ruoyi.web.controller.endpoint;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.web.core.config.interceptor.TrackerHandshakeInterceptor;
import com.ruoyi.web.remote.RemoteCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener; // 🚨 引入事件监听器
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent; // 🚨 引入断开连接事件

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Controller
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private RedisCache redisCache;

    // --- Redis 键常量 ---
    public static final String ACTIVE_SESSIONS_KEY = "TRACKER:ACTIVE_SESSIONS";
    public static final String USER_STATE_PREFIX = "TRACKER:USER_STATE:";

    /**
     * 接收来自前端用户页面发送的追踪数据，并广播其完整状态。
     */
    @MessageMapping("/receive_data")
    public void handleUserMessage(String message, SimpMessageHeaderAccessor headerAccessor) {

        // 1. 获取核心身份信息
        String clientIp = (String) headerAccessor.getSessionAttributes().get(TrackerHandshakeInterceptor.HTTP_IP_KEY);
        String sessionIdFromSession = (String) headerAccessor.getSessionAttributes().get(TrackerHandshakeInterceptor.SESSION_ID_KEY);

        JSONObject payload = JSONObject.parseObject(message, JSONObject.class);

        String eventType = payload.containsKey("event") ? payload.getString("event") : "Unknown";
        String sessionIdFromPayload = payload.containsKey("session_id") ? payload.getString("session_id") : "N/A";

        // 确定权威 Session ID
        String authoritativeSessionId = (sessionIdFromSession != null) ? sessionIdFromSession : sessionIdFromPayload;
        if (authoritativeSessionId.equals("N/A")) {
            log.error("无法获取权威 Session ID，放弃处理消息。");
            return;
        }

        payload.put("userIp", clientIp);
        payload.put("serverReceivedTime", Instant.now().toString());
        payload.put("session_id", authoritativeSessionId); // 确保 payload 中使用权威 ID

        log.info("收到事件: {}, IP: {}, SessionID: {}, Page: {}",
                eventType, clientIp, authoritativeSessionId, payload.getString("page"));

        // 2. 核心状态合并
        JSONObject currentState = getOrCreateCurrentState(authoritativeSessionId);

        // 用于存储最近活动的字段和值（在 InputUpdate 事件中特别有用）
        String lastActiveField = null;
        String lastActiveValue = null;


        if ("StateSync".equals(eventType)) {
            JSONObject syncedData = payload.getJSONObject("synced_data");
            if (syncedData != null && !syncedData.isEmpty()) {
                syncedData.forEach(currentState::put);
            }
            log.warn("✅ Session {} 重连并完成状态同步，当前页面: {}", authoritativeSessionId, payload.getString("page"));
        } else if ("InputUpdate".equals(eventType)) {
            // 从原始消息中提取 field 和 value
            lastActiveField = payload.getString("field");
            lastActiveValue = payload.getString("value");

            if (lastActiveField != null && lastActiveValue != null) {
                // 将输入更新合并到 currentState 中
                currentState.put(lastActiveField, lastActiveValue);
                // 确保 InputUpdate 的 field 和 value 也能被监控台识别
                currentState.put("lastActiveField", lastActiveField);
                currentState.put("lastActiveValue", lastActiveValue);
            }
        } else if ("FormSubmit".equals(eventType) || "FinalFormSubmit".equals(eventType)) {
            JSONObject formData = payload.getJSONObject("data");
            if (formData != null && !formData.isEmpty()) {
                formData.forEach(currentState::put);
            }
        }

        // 3. 更新元数据（将原始 payload 中的非用户输入元数据合并到 currentState）
        // 这一步确保了设备信息、IP、page等元数据总是最新的
        payload.keySet().stream()
                .filter(key -> !key.equals("data") && !key.equals("synced_data") && !key.equals("field") && !key.equals("value"))
                .forEach(key -> currentState.put(key, payload.get(key)));

        // 4. 存储更新后的状态到 Redis
        redisCache.setCacheObject(USER_STATE_PREFIX + authoritativeSessionId, currentState.toString());

        // 5. 将 Session ID 加入活跃列表
        Set<String> set = new HashSet<>();
        set.add(authoritativeSessionId);
        redisCache.setCacheSet(ACTIVE_SESSIONS_KEY, set);

        // 6. 🌟 核心优化：广播【完整、最新的 currentState】，而不是原始的 payload
        // 这样，InputUpdate事件也会推送一个包含所有字段的完整对象
        messagingTemplate.convertAndSend("/topic/updates", currentState.toString());

        // 注意：在 InputUpdate 事件中，currentState 现在包含了所有已知的字段数据
        // 同时，它也包含了 "field" 和 "value" 字段（被重命名为 lastActiveField/Value）
        // 以便前端能区分哪个是最近活动的字段。
    }


    /**
     * 🚨 新增：监听 WebSocket 连接断开事件 (实现即时离线)
     */
    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        // 1. 从 session attributes 中获取在握手阶段存储的权威 Session ID
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String authoritativeSessionId = (String) headerAccessor.getSessionAttributes()
                .get(TrackerHandshakeInterceptor.SESSION_ID_KEY);

        if (authoritativeSessionId != null) {
            log.warn("🚨 Session 断开连接：{}, 移除活跃列表并发送离线通知。", authoritativeSessionId);

            // 2. 从活跃列表中移除（仅移除，不删除状态数据）
            redisCache.deleteCacheSetMember(ACTIVE_SESSIONS_KEY, authoritativeSessionId);

            // 3. 构造离线通知消息
            JSONObject offlineMessage = new JSONObject();
            offlineMessage.put("event", "Offline"); // 明确标记为离线事件
            offlineMessage.put("session_id", authoritativeSessionId);
            offlineMessage.put("timestamp", Instant.now().toString());

            // 4. 广播离线通知给监控台
            messagingTemplate.convertAndSend("/topic/updates", offlineMessage.toString());
        }
    }

    /**
     * 辅助方法：从 Redis 获取或创建一个新的状态对象，包含设备信息。
     */
    private JSONObject getOrCreateCurrentState(String sessionId) {
        String stateJson = redisCache.getCacheObject(USER_STATE_PREFIX + sessionId);

        if (stateJson != null) {
            return JSONObject.parseObject(stateJson);
        }
        // 如果是新会话，则创建空的 JSON 对象
        return new JSONObject();
    }

    /**
     * 接收来自监控台的指令。
     */
    @MessageMapping("/command")
    public void handleRemoteCommand(RemoteCommand command) {
        if ("Redirect".equals(command.getCommand())) {
            String sessionId = command.getSession_id();
            String targetTopic = "/topic/user/" + sessionId;
            messagingTemplate.convertAndSend(targetTopic, command);
            log.info("✅ 成功转发跳转指令到用户: {}, 目标: {}", sessionId, command.getTarget_url());
        } else {
            log.warn("⚠️ 收到未知远程指令: {}", command.getCommand());
        }
    }

    /**
     * 🌟 核心新增方法：处理监控台的历史数据请求
     */
    @MessageMapping("/request_history")
    public void handleHistoryRequest() {
        try {
            // 注意：这里需要获取 Redis 中存储的 Set 集合，而不是仅获取 ACTIVE_SESSIONS_KEY 的值
            Set<Object> activeSessions = redisCache.getCacheSet(ACTIVE_SESSIONS_KEY);

            if (activeSessions == null || activeSessions.isEmpty()) {
                log.info("监控台请求历史数据，但当前无活跃会话。");
                return;
            }

            log.info("监控台请求历史数据，找到 {} 个活跃会话。", activeSessions.size());

            // 遍历所有活跃 Session，并获取其最新状态
            for (Object sessionIdObj : activeSessions) {
                String sessionId = (String) sessionIdObj;
                String stateJson = redisCache.getCacheObject(USER_STATE_PREFIX + sessionId);

                if (stateJson != null) {
                    // 将每个用户的最新【完整状态】发送到 /topic/updates
                    messagingTemplate.convertAndSend("/topic/updates", stateJson);
                    log.debug("发送历史状态给监控台: Session {}", sessionId);
                }
            }

        } catch (Exception e) {
            log.error("处理历史数据请求时发生错误: ", e);
        }
    }

    /**
     * 🌟 核心新增方法：处理监控台请求清除离线记录 (保持不变)
     */
    @MessageMapping("/clear_offline")
    public void handleClearOffline(String message) {
        JSONObject payload = JSONObject.parseObject(message, JSONObject.class);
        if (payload.containsKey("sessionIds") && payload.getJSONArray("sessionIds") != null) {

            JSONArray sessionIdsArray = payload.getJSONArray("sessionIds");

            for (int i = 0; i < sessionIdsArray.size(); i++) {
                String sessionId = sessionIdsArray.getString(i);
                if (sessionId != null) {
                    // 1. 从活跃列表中移除 (已在 disconnect 事件中完成，这里再次执行是安全的)
                    // redisCache.deleteCacheSetMember(ACTIVE_SESSIONS_KEY, sessionId);
                    // 2. 只有在这里才执行删除用户状态缓存的操作 (USER_STATE_PREFIX)
                    redisCache.deleteObject(USER_STATE_PREFIX + sessionId);
                    log.info("从 Redis 中清除了离线会话状态: {}", sessionId);
                }
            }
            log.info("注意：离线会话已从活跃列表中移除，但只有在点击删除后才清除状态数据。");
        }
    }
}