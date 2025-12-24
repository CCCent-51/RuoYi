package com.ruoyi.web.controller.endpoint;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.RedisConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.system.service.IOnlineUserService;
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
import java.util.*;

import static com.ruoyi.common.constant.WebSocketConstants.HTTP_IP_KEY;
import static com.ruoyi.common.constant.WebSocketConstants.SESSION_ID_KEY;

@Controller
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private IOnlineUserService onlineUserService;

    @Autowired
    private RedisCache redisCache;

    @MessageMapping("/receive_data")
    public void handleUserMessage(String message, SimpMessageHeaderAccessor headerAccessor) {
        if (message == null || message.isEmpty()) return;
        JSONObject payload = JSONObject.parseObject(message);

        // 1. 获取 Session ID (优先从属性拿，其次从消息体拿)
        String sessionId = (String) headerAccessor.getSessionAttributes().get(SESSION_ID_KEY);
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = payload.getString("session_id");
            if (sessionId != null) {
                headerAccessor.getSessionAttributes().put(SESSION_ID_KEY, sessionId);
            }
        }

        if (sessionId == null) {
            log.error("无法识别的会话消息: {}", message);
            return;
        }

        // 2. 基础元数据处理
        String clientIp = (String) headerAccessor.getSessionAttributes().get(HTTP_IP_KEY);
        String eventType = payload.getString("event");
        String currentPage = payload.getString("page");
        String currentStatus = payload.getString("status");

        // 3. 获取/初始化 Redis 状态对象
        JSONObject currentState = getOrCreateCurrentState(sessionId);
        currentState.put("sessionId", sessionId);
        currentState.put("userIp", clientIp != null ? clientIp : "127.0.0.1");
        currentState.put("lastActivePage", currentPage);
        currentState.put("currentStatus", currentStatus);
        currentState.put("updateTime", Instant.now().toString());

        // 4. 分事件逻辑处理
        switch (eventType) {
            case "PageEnter":
                handlePageLoadEvent(payload, currentState);
                break;
            case "InputUpdate":
                updateCurrentPageSnapshot(currentState, currentPage, payload.getString("field"), payload.getString("value"), currentStatus);
                break;
            case "PageNext":
            case "FinalFormSubmit":
                handlePageSubmitEventAndPersist(payload, currentState);
                break;
            default:
                log.info("未处理事件类型: {}", eventType);
                break;
        }

        // 5. 持久化到 Redis
        redisCache.setCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId, currentState.toString());

        // 维护活跃 Session 列表 (使用 Set 结构)
        HashSet<String> hashSet = new HashSet<>();
        hashSet.add(sessionId);
        redisCache.setCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY, hashSet);
        handleOnlineStatsRequest();
        // 6. 广播给监控台
        messagingTemplate.convertAndSend("/topic/updates", currentState.toString());
    }

    private void handlePageLoadEvent(JSONObject payload, JSONObject currentState) {
        String currentPage = payload.getString("page");
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
            currentState.put("pageLink", pageLink);
        }

        JSONObject targetNode = null;
        for (int i = 0; i < pageLink.size(); i++) {
            if (currentPage.equals(pageLink.getJSONObject(i).getString("page"))) {
                targetNode = pageLink.getJSONObject(i);
                break;
            }
        }

        if (targetNode == null) {
            targetNode = new JSONObject();
            targetNode.put("page", currentPage);
            targetNode.put("entryTime", Instant.now().toString());
            targetNode.put("dataList", new JSONArray());
            targetNode.getJSONArray("dataList").add(new JSONObject()); // 开启首个快照
            pageLink.add(targetNode);
        }
    }

    private void updateCurrentPageSnapshot(JSONObject currentState, String page, String field, String value, String status) {
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        if (pageLink == null) {
            pageLink = new JSONArray();
            currentState.put("pageLink", pageLink);
        }

        // 1. 准确定位或创建页面节点
        JSONObject targetNode = null;
        for (int i = 0; i < pageLink.size(); i++) {
            JSONObject node = pageLink.getJSONObject(i);
            if (page.equals(node.getString("page"))) {
                targetNode = node;
                break;
            }
        }

        // 如果用户在当前页面第一次输入，pageLink里还没这个页面，立即创建
        if (targetNode == null) {
            targetNode = new JSONObject();
            targetNode.put("page", page);
            targetNode.put("entryTime", Instant.now().toString());
            targetNode.put("dataList", new JSONArray());
            targetNode.put("type", "active");
            pageLink.add(targetNode);
        }

        // 2. 【核心修改】懒加载快照对象
        JSONArray dataList = targetNode.getJSONArray("dataList");
        JSONObject currentSnapshot = null;

        if (dataList.isEmpty()) {
            // 情况A：这个页面刚创建，还没有任何快照，立即创建一个
            currentSnapshot = new JSONObject();
            dataList.add(currentSnapshot);
        } else {
            // 情况B：已有快照，检查最后一个快照是否已经“封存”（即已提交/跳转）
            JSONObject lastSnap = dataList.getJSONObject(dataList.size() - 1);
            if (lastSnap.containsKey("_finishTime")) {
                // 如果最后一个快照已经完成了，说明这次 InputUpdate 是新一轮的输入，创建新快照
                currentSnapshot = new JSONObject();
                dataList.add(currentSnapshot);
            } else {
                // 如果最后一个快照没完成，直接复用它
                currentSnapshot = lastSnap;
            }
        }

        // 3. 填充数据
        currentSnapshot.put(field, value);
        currentSnapshot.put("_updateTime", Instant.now().toString());

        // 同步更新业务预览（用于前端卡片平铺展示）
        JSONObject preview = currentState.getJSONObject("businessPreview");
        if (preview == null) {
            preview = new JSONObject();
            currentState.put("businessPreview", preview);
        }
        preview.put(field, value);
    }

    private void handlePageSubmitEventAndPersist(JSONObject payload, JSONObject currentState) {
        log.info("打印payload：{}",payload.toString());
        String currentPage = payload.getString("page");
        JSONObject pageData = payload.getJSONObject("page_data");
        JSONArray pageLink = currentState.getJSONArray("pageLink");
        String eventType = payload.getString("event"); // 获取事件类型

        if (pageLink == null) return;

        for (int i = 0; i < pageLink.size(); i++) {
            JSONObject node = pageLink.getJSONObject(i);
            if (currentPage.equals(node.getString("page"))) {
                JSONArray dataList = node.getJSONArray("dataList");
                if (dataList == null) dataList = new JSONArray();

                // 🚨 逻辑优化：填充当前正在填写的快照
                if (dataList.isEmpty()) dataList.add(new JSONObject());
                JSONObject currentSnapshot = dataList.getJSONObject(dataList.size() - 1);

                if (pageData != null) {
                    currentSnapshot.putAll(pageData);
                    currentState.putAll(pageData); // 拍扁到根部方便预览
                }

                // 标记这个快照的状态
                currentSnapshot.put("_finishTime", Instant.now().toString());
                currentSnapshot.put("_snapshotStatus", "FinalFormSubmit".equals(eventType) ? "最终提交完成" : "完成步骤跳转");
                currentSnapshot.put("_eventType", eventType);

                node.put("type", "complete");
                break;
            }
        }
    }

    private JSONObject getOrCreateCurrentState(String sessionId) {
        Object state = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sessionId);
        if (state != null) {
            return JSONObject.parseObject(state.toString());
        }
        return new JSONObject();
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sid = (String) headerAccessor.getSessionAttributes().get(SESSION_ID_KEY);
        if (sid != null) {
            // 仅仅从活跃列表移除，保留 Redis 数据供查看历史
            redisCache.deleteCacheSetMember(RedisConstants.ACTIVE_SESSIONS_KEY, sid);

            JSONObject offline = new JSONObject();
            offline.put("event", "Offline");
            offline.put("session_id", sid);
            messagingTemplate.convertAndSend("/topic/updates", offline.toString());

            // 更新在线统计
            handleOnlineStatsRequest();
        }
    }

    @MessageMapping("/request_history")
    public void handleHistoryRequest() {
        Set<Object> activeSessions = redisCache.getCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY);
        if (activeSessions != null) {
            for (Object sid : activeSessions) {
                Object state = redisCache.getCacheObject(RedisConstants.USER_STATE_PREFIX + sid.toString());
                if (state != null) {
                    messagingTemplate.convertAndSend("/topic/updates", state.toString());
                }
            }
        }
    }

    @MessageMapping("/request_online_stats")
    public void handleOnlineStatsRequest() {
        Map<String, Object> stats = onlineUserService.getOnlineStats();
        messagingTemplate.convertAndSend("/topic/online_stats", stats);
    }

    @MessageMapping("/delete_offline")
    public void handleDeleteOfflineData() {
        // 清理所有 Redis 缓存数据逻辑
        Collection<String> keys = redisCache.keys(RedisConstants.USER_STATE_PREFIX + "*");
        for (String key : keys) {
            redisCache.deleteObject(key);
        }
        redisCache.deleteObject(RedisConstants.ACTIVE_SESSIONS_KEY);
        log.info("已手动清理所有离线追踪缓存");
    }

    @MessageMapping("/send_command")
    public void handleRemoteCommand(String content) {
        JSONObject cmd = JSONObject.parseObject(content);
        String sid = cmd.getString("session_id");
        // 广播至该用户的专用订阅频道
        messagingTemplate.convertAndSend("/topic/user/" + sid, cmd);
    }

    @MessageMapping("/disconnect")
    public void forceDisconnect(String sessionId) {
        JSONObject disconnectCmd = new JSONObject();
        disconnectCmd.put("event", "ForceDisconnect");
        disconnectCmd.put("reason", "管理员强制断开");
        messagingTemplate.convertAndSend("/topic/user/" + sessionId, disconnectCmd);
    }
}