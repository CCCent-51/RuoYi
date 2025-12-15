package com.ruoyi.web.controller.endpoint;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.RedisConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.system.service.IOnlineUserService;
import com.ruoyi.web.core.config.interceptor.TrackerHandshakeInterceptor;
import com.ruoyi.web.remote.RemoteCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Controller
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private IOnlineUserService onlineUserService;

    @Autowired
    private RedisCache redisCache;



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
        payload.put("session_id", authoritativeSessionId);

        log.info("收到事件: {}, IP: {}, SessionID: {}, Page: {}",
                eventType, clientIp, authoritativeSessionId, payload.getString("page"));

        // 2. 核心状态合并
        JSONObject currentState = getOrCreateCurrentState(authoritativeSessionId);

        // 用于存储最近活动的字段和值
        String lastActiveField = null;
        String lastActiveValue = null;

        // 3. 根据不同事件类型处理数据
        if ("PageLoad".equals(eventType)) {
            // 🌟🌟 新增：处理页面加载事件，记录页面进入
            handlePageLoadEvent(authoritativeSessionId, payload, currentState);
            log.info("📄 Session {} 进入页面: {}", authoritativeSessionId, payload.getString("page"));

        } else if ("StateSync".equals(eventType)) {
            JSONObject syncedData = payload.getJSONObject("synced_data");
            if (syncedData != null && !syncedData.isEmpty()) {
                syncedData.forEach(currentState::put);
            }
            log.warn("✅ Session {} 重连并完成状态同步，当前页面: {}", authoritativeSessionId, payload.getString("page"));

        } else if ("InputUpdate".equals(eventType)) {
            lastActiveField = payload.getString("field");
            lastActiveValue = payload.getString("value");

            if (lastActiveField != null && lastActiveValue != null) {
                currentState.put(lastActiveField, lastActiveValue);
                currentState.put("lastActiveField", lastActiveField);
                currentState.put("lastActiveValue", lastActiveValue);
            }

        } else if ("FormSubmit".equals(eventType) || "FinalFormSubmit".equals(eventType)) {
            JSONObject formData = payload.getJSONObject("data");
            if (formData != null && !formData.isEmpty()) {
                formData.forEach(currentState::put);
            }

        } else if ("PageNext".equals(eventType)) { // 🌟 新增：处理下一步事件
            handlePageNextEvent(authoritativeSessionId, payload, currentState);
        }

        // 4. 更新元数据
        payload.keySet().stream()
                .filter(key -> !key.equals("data") && !key.equals("synced_data") && !key.equals("field") && !key.equals("value") && !key.equals("pageLink"))
                .forEach(key -> currentState.put(key, payload.get(key)));
        currentState.remove("page_data");
        // 5. 存储更新后的状态到 Redis
        redisCache.setCacheObject(RedisConstants.USER_STATE_PREFIX + authoritativeSessionId, currentState.toString());

        // 6. 将 Session ID 加入活跃列表
        Set<String> set = new HashSet<>();
        set.add(authoritativeSessionId);
        redisCache.setCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY, set);

        // 7. 广播完整状态
        messagingTemplate.convertAndSend("/topic/updates", currentState.toString());
    }


    /**
     * 🌟🌟 优化：处理页面加载事件，避免重复记录
     */
    private void handlePageLoadEvent(String sessionId, JSONObject payload, JSONObject currentState) {
        String currentPage = payload.getString("page");

        // 获取或创建页面链路
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
        }

        // 🌟🌟 关键：检查是否已经记录了当前页面的进入
        boolean pageAlreadyRecorded = false;
        for (int i = 0; i < pageLink.size(); i++) {
            JSONObject existingEntry = pageLink.getJSONObject(i);
            if (currentPage.equals(existingEntry.getString("page")) &&
                    "enter".equals(existingEntry.getString("type"))) {
                // 页面已存在，更新最后活跃时间
                existingEntry.put("timestamp", Instant.now().toString());
                pageAlreadyRecorded = true;
                break;
            }
        }

        if (!pageAlreadyRecorded) {
            // 记录新的页面进入
            JSONObject pageEntry = new JSONObject();
            pageEntry.put("page", currentPage);
            pageEntry.put("timestamp", Instant.now().toString());
            pageEntry.put("type", "enter"); // 标记为进入页面
            pageEntry.put("event", "PageLoad");
            pageLink.add(pageEntry);

            log.info("✅ 记录新页面进入: Session {}, 页面: {}", sessionId, currentPage);
        } else {
            log.info("🔄 更新已有页面活跃时间: Session {}, 页面: {}", sessionId, currentPage);
        }

        currentState.put("pageLink", pageLink);
    }

    /**
     * 🌟🌟 优化：处理下一步事件，标记页面完成而不是重复记录
     */
    private void handlePageNextEvent(String sessionId, JSONObject payload, JSONObject currentState) {
        String currentPage = payload.getString("page");
        JSONObject pageData = payload.getJSONObject("page_data");

        log.info("📝📝 处理下一步事件 - Session: {}, 页面: {}, 数据字段数: {}",
                sessionId, currentPage, pageData != null ? pageData.size() : 0);

        if (pageData != null && !pageData.isEmpty()) {
            // 将页面数据合并到当前状态
            pageData.forEach(currentState::put);
        }

        // 🌟🌟 关键：标记当前页面为完成状态，而不是添加新记录
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
            currentState.put("pageLink", pageLink);
        }

        // 查找当前页面的进入记录，并标记为完成
        boolean markedAsComplete = false;
        for (int i = pageLink.size() - 1; i >= 0; i--) {
            JSONObject existingEntry = pageLink.getJSONObject(i);
            if (currentPage.equals(existingEntry.getString("page")) &&
                    "enter".equals(existingEntry.getString("type"))) {
                // 标记为完成
                existingEntry.put("type", "complete");
                existingEntry.put("completionTime", Instant.now().toString());
                if (pageData != null && !pageData.isEmpty()) {
                    existingEntry.put("page_data", pageData);
                }
                markedAsComplete = true;
                log.info("✅ 标记页面完成: Session {}, 页面: {}", sessionId, currentPage);
                break;
            }
        }

        // 如果没有找到进入记录，创建一个完成记录
        if (!markedAsComplete) {
            JSONObject completionEntry = new JSONObject();
            completionEntry.put("page", currentPage);
            completionEntry.put("timestamp", Instant.now().toString());
            completionEntry.put("completionTime", Instant.now().toString());
            completionEntry.put("type", "complete");
            completionEntry.put("event", "PageNext");
            if (pageData != null && !pageData.isEmpty()) {
                completionEntry.put("page_data", pageData);
            }
            pageLink.add(completionEntry);
            log.info("📝 创建页面完成记录: Session {}, 页面: {}", sessionId, currentPage);
        }

        // 保存页面快照到独立键
        String snapshotKey = "TRACKER:PAGE_SNAPSHOT:" + sessionId + ":" + currentPage + ":" + System.currentTimeMillis();
        JSONObject pageSnapshot = new JSONObject();
        pageSnapshot.put("page", currentPage);
        pageSnapshot.put("timestamp", Instant.now().toString());
        pageSnapshot.put("type", "complete");
        pageSnapshot.put("page_data", pageData != null ? pageData : new JSONObject());
        redisCache.setCacheObject(snapshotKey, pageSnapshot.toString());
    }

    /**
     * 获取或创建页面历史记录
     */
    private JSONArray getOrCreatePageHistory(String sessionId) {
        String historyJson = redisCache.getCacheObject(RedisConstants.PAGE_HISTORY_PREFIX + sessionId);
        if (historyJson != null) {
            return JSONArray.parseArray(historyJson);
        }
        return new JSONArray();
    }

    /**
     * 🌟 新增：专门处理页面链路数据查询的接口
     */
    @MessageMapping("/request_page_history")
    public void handlePageHistoryRequest(String message) {
        try {
            JSONObject request = JSONObject.parseObject(message);
            String sessionId = request.getString("session_id");

            JSONArray pageHistory = getOrCreatePageHistory(sessionId);
            JSONObject response = new JSONObject();
            response.put("session_id", sessionId);
            response.put("page_history", pageHistory);
            response.put("timestamp", Instant.now().toString());

            messagingTemplate.convertAndSend("/topic/page_history/" + sessionId, response.toString());

        } catch (Exception e) {
            log.error("处理页面历史请求时发生错误: ", e);
        }
    }

    /**
     * 🚨 监听 WebSocket 连接断开事件 (保持不变)
     */
    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String authoritativeSessionId = (String) headerAccessor.getSessionAttributes()
                .get(TrackerHandshakeInterceptor.SESSION_ID_KEY);

        if (authoritativeSessionId != null) {
            log.warn("🚨 Session 断开连接：{}, 移除活跃列表并发送离线通知。", authoritativeSessionId);

            redisCache.deleteCacheSetMember(RedisConstants.ACTIVE_SESSIONS_KEY, authoritativeSessionId);

            JSONObject offlineMessage = new JSONObject();
            offlineMessage.put("event", "Offline");
            offlineMessage.put("session_id", authoritativeSessionId);
            offlineMessage.put("timestamp", Instant.now().toString());

            messagingTemplate.convertAndSend("/topic/updates", offlineMessage.toString());
        }
    }

    /**
     * 辅助方法：从 Redis 获取或创建一个新的状态对象
     */
    private JSONObject getOrCreateCurrentState(String sessionId) {
        String stateJson = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId);
        if (stateJson != null) {
            return JSONObject.parseObject(stateJson);
        }
        return new JSONObject();
    }

    /**
     * 接收来自监控台的指令 (保持不变)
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
     * 处理监控台的历史数据请求 (保持不变)
     */
    @MessageMapping("/request_history")
    public void handleHistoryRequest() {
        try {
            Set<Object> activeSessions = redisCache.getCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY);
            if (activeSessions == null || activeSessions.isEmpty()) {
                log.info("监控台请求历史数据，但当前无活跃会话。");
                return;
            }

            log.info("监控台请求历史数据，找到 {} 个活跃会话。", activeSessions.size());

            for (Object sessionIdObj : activeSessions) {
                String sessionId = (String) sessionIdObj;
                String stateJson = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId);

                if (stateJson != null) {
                    messagingTemplate.convertAndSend("/topic/updates", stateJson);
                    log.debug("发送历史状态给监控台: Session {}", sessionId);
                }
            }

        } catch (Exception e) {
            log.error("处理历史数据请求时发生错误: ", e);
        }
    }

    /**
     * 处理监控台请求清除离线记录 (保持不变)
     */
    @MessageMapping("/clear_offline")
    public void handleClearOffline(String message) {
        JSONObject payload = JSONObject.parseObject(message, JSONObject.class);
        if (payload.containsKey("sessionIds") && payload.getJSONArray("sessionIds") != null) {
            JSONArray sessionIdsArray = payload.getJSONArray("sessionIds");
            for (int i = 0; i < sessionIdsArray.size(); i++) {
                String sessionId = sessionIdsArray.getString(i);
                if (sessionId != null) {
                    redisCache.deleteObject(RedisConstants.USER_STATE_PREFIX + sessionId);
                    // 🌟 同时清除页面历史记录
                    redisCache.deleteObject(RedisConstants.PAGE_HISTORY_PREFIX + sessionId);
                    log.info("从 Redis 中清除了离线会话状态和页面历史: {}", sessionId);
                }
            }
        }
    }

    /**
     * 🌟🌟 强制断开特定用户的连接
     */
    @MessageMapping("/disconnect")
    public void forceDisconnect(String sessionId) {
        try {
            String reason = "管理员强制断开";

            // 2. 通过WebSocket发送断开指令
            Map<String, Object> disconnectCommand = new HashMap<>();
            disconnectCommand.put("event", "ForceDisconnect");
            disconnectCommand.put("session_id", sessionId);
            disconnectCommand.put("reason", reason);
            disconnectCommand.put("timestamp", Instant.now().toString());
            disconnectCommand.put("admin_action", true);

            // 发送给特定用户
            String targetTopic = "/queue/commands/" + sessionId;
            messagingTemplate.convertAndSend(targetTopic, disconnectCommand);

            // 3. 记录断开操作
            log.info("管理员强制断开连接 - 会话: {}, 原因: {}", sessionId, reason);

        } catch (Exception e) {
            log.error("强制断开连接失败", e);
        }
    }

    /**
     * 🌟🌟 新增：推送在线人数统计
     */
    @MessageMapping("/request_online_stats")
    public void handleOnlineStatsRequest() {
        try {
            // 获取当前在线人数统计
            Map<String, Object> stats = onlineUserService.getOnlineStats();

            // 发送给请求的客户端
            messagingTemplate.convertAndSend(
                    "/topic/online_stats",
                    stats
            );

            log.info("已发送在线统计给会话,stats: {}", stats);

        } catch (Exception e) {
            log.error("处理在线统计请求失败: ", e);
        }
    }

}