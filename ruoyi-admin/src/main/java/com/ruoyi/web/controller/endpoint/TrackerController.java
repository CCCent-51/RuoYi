package com.ruoyi.web.controller.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.web.remote.RemoteCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.io.IOException;
import java.util.HashSet;

@Controller
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // 使用 RuoYi 默认的 JSON 序列化工具
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private RedisCache redisCache;

    public static final String ACTIVE_SESSIONS_KEY = "TRACKER:ACTIVE_SESSIONS";
    public static final String USER_STATE_PREFIX = "TRACKER:USER_STATE:";

    /**
     * 接收来自前端用户页面（LoginPage.html）发送的追踪数据。
     * 路径是 /app/receive_data
     *
     * @param message 前端发送的 JSON 字符串
     */
    @MessageMapping("/receive_data")
    public void handleUserMessage(String message) {
        try {
            JsonNode payload = objectMapper.readTree(message);

            String eventType = payload.has("event") ? payload.get("event").asText() : "Unknown";
            String sessionId = payload.has("session_id") ? payload.get("session_id").asText() : "N/A";

            log.info("收到事件: {}, payload: {}", eventType, payload);

            // 🌟 优化 1: 存储用户的最新状态
            redisCache.setCacheObject(USER_STATE_PREFIX + sessionId, payload.toString());

            // 🌟 优化 2: 将 Session ID 加入活跃列表 (使用 Set)
            // 假设 redisCache 提供了 Set 操作，如果 RuoYi 的 RedisCache 不提供 setAdd，
            // 则需要手动注入 RedisTemplate，或者使用 List 模拟。
            // 这里使用 RedisTemplate 的 SADD 命令（假设已注入）
            // 如果使用 RuoYi 的 RedisCache，可能需要使用它的底层 API 或查找替代方法。
            // 假设 RuoYi 的 setCacheSet 类似 SADD
            HashSet<String> set = new HashSet<>();
            set.add(sessionId);
            redisCache.setCacheSet(ACTIVE_SESSIONS_KEY, set);

            if ("FormSubmit".equals(eventType)) {
                JsonNode dataNode = payload.get("data");
                if (dataNode != null && dataNode.isObject()) {
                    // 🌟 关键修正：确保 data 节点下的所有字段被完整转发
                    // 前端 FormSubmit 事件中，所有字段都在 data 节点下，我们直接转发整个 payload 即可。
                    System.out.println("FormSubmit 提交了多字段数据: " + dataNode.toString());

                    // TODO: 在这里执行持久化/验证操作
                }
            }

            // 广播完整的原始 payload 给 Vue 管理端，由 Vue 端进行数据解析和展示。
            // 广播目的地是 /topic/updates
            messagingTemplate.convertAndSend("/topic/updates", payload.toString());

        } catch (IOException e) {
            System.err.println("处理 WebSocket 消息时发生错误: " + e.getMessage());
        }
    }


    // 接收来自监控台的指令，路径与前端 COMMAND_DESTINATION 匹配
    // @MessageMapping("/command") 意味着接收客户端发送到 /app/command 的消息
    @MessageMapping("/command")
    public void handleRemoteCommand(RemoteCommand command) {

        // 1. 验证命令类型
        if ("Redirect".equals(command.getCommand())) {
            String sessionId = command.getSession_id();

            // 2. 构造目标主题路径：用户端订阅的私有通道
            // 格式必须与用户端 LoginPage.html 中订阅的 COMMAND_TOPIC 匹配
            String targetTopic = "/topic/user/" + sessionId;

            // 3. 将指令消息定向转发给目标用户
            // convertAndSend(主题, 消息体)
            messagingTemplate.convertAndSend(targetTopic, command);

            System.out.println("✅ 成功转发跳转指令到用户: " + sessionId + ", 目标: " + command.getTarget_url());
        } else {
            System.out.println("⚠️ 收到未知远程指令: " + command.getCommand());
        }
    }

    /**
     * 🌟 核心新增方法：处理监控台的历史数据请求
     * Vue 监控端连接后会发送请求到 /app/request_history
     */
    @MessageMapping("/request_history")
    public void handleHistoryRequest() {
        try {
            // 1. 获取所有活跃的 Session ID
            // 假设 redisCache 提供了 getCacheSet 获取 Set 的方法
            java.util.Set<Object> activeSessions = redisCache.getCacheSet(ACTIVE_SESSIONS_KEY);

            if (activeSessions == null || activeSessions.isEmpty()) {
                log.info("监控台请求历史数据，但当前无活跃会话。");
                return;
            }

            log.info("监控台请求历史数据，找到 {} 个活跃会话。", activeSessions.size());

            // 2. 遍历所有活跃 Session，并获取其最新状态
            for (Object sessionIdObj : activeSessions) {
                String sessionId = (String) sessionIdObj;
                String stateJson = redisCache.getCacheObject(USER_STATE_PREFIX + sessionId);

                if (stateJson != null) {
                    // 3. 将每个用户的最新状态作为普通消息发送到 /topic/updates
                    // 监控台会像处理实时消息一样处理这些历史数据
                    messagingTemplate.convertAndSend("/topic/updates", stateJson);
                }
            }

        } catch (Exception e) {
            log.error("处理历史数据请求时发生错误: ", e);
        }
    }

    /**
     * 🌟 核心新增方法：处理监控台请求清除离线记录
     * 监控台将已确认为离线的 sessionId 列表发送到此端点，后端进行清理。
     * 路径：/app/clear_offline
     */
    @MessageMapping("/clear_offline")
    public void handleClearOffline(String message) {
        try {
            JsonNode payload = objectMapper.readTree(message);
            if (payload.has("sessionIds") && payload.get("sessionIds").isArray()) {

                for (final JsonNode sessionIdNode : payload.get("sessionIds")) {
                    String sessionId = sessionIdNode.asText();
                    if (sessionId != null) {
                        // 1. 从活跃列表中移除
                        redisCache.deleteCacheSetMember(ACTIVE_SESSIONS_KEY, sessionId);
                        // 2. 删除用户状态缓存
                        redisCache.deleteObject(USER_STATE_PREFIX + sessionId);
                        log.info("从 Redis 中清除了离线会话: {}", sessionId);
                    }
                }
            }
        } catch (IOException e) {
            log.error("处理清除离线记录请求时发生错误: ", e);
        }
    }
}