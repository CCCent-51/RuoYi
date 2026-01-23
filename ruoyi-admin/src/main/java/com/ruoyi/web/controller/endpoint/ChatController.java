package com.ruoyi.web.controller.endpoint;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysUserOnline;
import com.ruoyi.system.service.ISysUserOnlineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.common.constant.CacheConstants.LOGIN_TOKEN_KEY;

/**
 * 群聊WebSocket控制器
 */
@Slf4j
@Controller
@RequestMapping("/chat")
public class ChatController {

    // 群聊消息主题
    public static final String GROUP_CHAT_TOPIC = "/topic/group_chat";
    // 用户状态更新主题
    public static final String USER_STATUS_TOPIC = "/topic/user_status";
    // Redis消息存储键
    public static final String REDIS_GROUP_MESSAGES_KEY = "group:chat:messages";

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserOnlineService userOnlineService;

    /**
     * 处理发送群聊消息
     */
    @MessageMapping("/send_message")
    public void handleSendMessage(String message, StompHeaderAccessor accessor) {
        try {
            JSONObject messageObj = JSONObject.parseObject(message);
            String content = messageObj.getString("content");
            String senderId = messageObj.getString("senderId");
            String senderName = messageObj.getString("senderName");
            String senderAvatar = messageObj.getString("senderAvatar");

            // 验证消息内容
            if (StringUtils.isEmpty(content)) {
                return;
            }

            // 从消息体中获取token
            String token = messageObj.getString("token");
            log.info("从消息体中获取的token: {}", token);

            // 如果消息体中没有token，从STOMP头中获取
            if (StringUtils.isEmpty(token)) {
                String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
                if (StringUtils.isNotEmpty(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
                    token = authorizationHeader.substring(7);
                    log.info("从STOMP头中获取的token: {}", token);
                }
            }

            // 根据token获取用户信息
            if (StringUtils.isNotEmpty(token)) {
                String tokenKey = LOGIN_TOKEN_KEY + token;
                Object cacheObject = redisCache.getCacheObject(tokenKey);
                if (cacheObject != null) {
                    try {
                        LoginUser user = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), LoginUser.class);
                        if (user != null && user.getUser() != null) {
                            senderId = user.getUser().getUserId().toString();
                            senderName = user.getUser().getUserName();
                            log.info("根据token获取的用户信息: userId={}, userName={}", senderId, senderName);
                        }
                    } catch (Exception e) {
                        log.error("解析登录用户信息失败: {}", e.getMessage(), e);
                    }
                }
            }

            // 构建消息对象
            JSONObject chatMessage = new JSONObject();
            // 使用UUID生成唯一消息ID，避免重复key问题
            chatMessage.put("id", java.util.UUID.randomUUID().toString());
            chatMessage.put("content", content);
            chatMessage.put("senderId", senderId);
            chatMessage.put("senderName", senderName);
            chatMessage.put("senderAvatar", senderAvatar);
            chatMessage.put("timestamp", Instant.now().toString());
            chatMessage.put("type", "message");

            // 存储消息到Redis，限制消息数量为500条
            List<Object> existingMessages = redisCache.getCacheList(REDIS_GROUP_MESSAGES_KEY);
            if (existingMessages != null && existingMessages.size() >= 500) {
                // 删除最早的消息
                existingMessages.remove(0);
                redisCache.deleteObject(REDIS_GROUP_MESSAGES_KEY);
                for (Object msg : existingMessages) {
                    redisCache.addCacheList(REDIS_GROUP_MESSAGES_KEY, msg);
                }
            }
            redisCache.addCacheList(REDIS_GROUP_MESSAGES_KEY, chatMessage);

            // 广播消息给所有客户端
            messagingTemplate.convertAndSend(GROUP_CHAT_TOPIC, chatMessage);
        } catch (Exception e) {
            log.error("处理群聊消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理用户加入群聊
     */
    @MessageMapping("/join_group")
    public void handleJoinGroup(String message, StompHeaderAccessor accessor) {
        try {
            JSONObject messageObj = JSONObject.parseObject(message);
            String userId = messageObj.getString("userId");
            String userName = messageObj.getString("userName");

            // 从消息体中获取token
            String token = messageObj.getString("token");
            log.info("从消息体中获取的token: {}", token);

            // 如果消息体中没有token，从STOMP头中获取
            if (StringUtils.isEmpty(token)) {
                String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
                if (StringUtils.isNotEmpty(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
                    token = authorizationHeader.substring(7);
                    log.info("从STOMP头中获取的token: {}", token);
                }
            }

            // 根据token获取用户信息
            if (StringUtils.isNotEmpty(token)) {
                String tokenKey = LOGIN_TOKEN_KEY + token;
                Object cacheObject = redisCache.getCacheObject(tokenKey);
                if (cacheObject != null) {
                    try {
                        LoginUser user = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), LoginUser.class);
                        if (user != null && user.getUser() != null) {
                            userId = user.getUser().getUserId().toString();
                            userName = user.getUser().getUserName();
                            log.info("根据token获取的用户信息: userId={}, userName={}", userId, userName);
                        }
                    } catch (Exception e) {
                        log.error("解析登录用户信息失败: {}", e.getMessage(), e);
                    }
                }
            }

            log.info("用户加入群聊: userId={}, userName={}", userId, userName);

            // 构建用户加入消息
            JSONObject joinMessage = new JSONObject();
            joinMessage.put("type", "user_joined");
            joinMessage.put("userId", userId);
            joinMessage.put("userName", userName);
            joinMessage.put("timestamp", Instant.now().toString());

            // 广播用户加入消息
            messagingTemplate.convertAndSend(GROUP_CHAT_TOPIC, joinMessage);

            // 广播用户状态更新
            broadcastUserStatus();
        } catch (Exception e) {
            log.error("处理用户加入群聊失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取群聊历史消息
     */
    @MessageMapping("/load_message")
    public void handleLoadMessage(String message, StompHeaderAccessor accessor) {
        try {
            JSONObject messageObj = JSONObject.parseObject(message);
            int limit = messageObj.getIntValue("limit", 20);
            int offset = messageObj.getIntValue("offset", 0);
            String userId = messageObj.getString("userId");

            // 从消息体中获取token
            String token = messageObj.getString("token");
            log.info("从消息体中获取的token: {}", token);

            // 如果消息体中没有token，从STOMP头中获取
            if (StringUtils.isEmpty(token)) {
                String authorizationHeader = accessor.getFirstNativeHeader("Authorization");
                if (StringUtils.isNotEmpty(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
                    token = authorizationHeader.substring(7);
                    log.info("从STOMP头中获取的token: {}", token);
                }
            }

            // 根据token获取用户信息
            String userInfo = "";
            if (StringUtils.isNotEmpty(token)) {
                String tokenKey = LOGIN_TOKEN_KEY + token;
                Object cacheObject = redisCache.getCacheObject(tokenKey);
                if (cacheObject != null) {
                    try {
                        LoginUser user = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), LoginUser.class);
                        if (user != null && user.getUser() != null) {
                            userId = user.getUser().getUserId().toString();
                            userInfo = user.getUser().getUserName();
                            log.info("根据token获取的用户信息: userId={}, userName={}", userId, userInfo);
                        }
                    } catch (Exception e) {
                        log.error("解析登录用户信息失败: {}", e.getMessage(), e);
                    }
                }
            }

            log.info("加载群聊历史消息: userId={}, limit={}, offset={}", userId, limit, offset);

            // 从Redis获取历史消息
            List<Object> allMessages = redisCache.getCacheList(REDIS_GROUP_MESSAGES_KEY);
            List<Object> messages = new ArrayList<>();
            
            // 根据offset和limit截取消息（最早的消息在前，最新的消息在后）
            if (allMessages != null && !allMessages.isEmpty()) {
                // 计算起始和结束位置（从最新的消息开始）
                int totalSize = allMessages.size();
                int start = Math.max(0, totalSize - offset - limit);
                int end = Math.max(0, totalSize - offset);
                if (start < end) {
                    messages = allMessages.subList(start, end);
                }
            }

            // 构建消息对象
            JSONObject response = new JSONObject();
            response.put("type", "messages_loaded");
            response.put("messages", messages);
            response.put("hasMore", messages.size() >= limit && (offset + limit) < (allMessages != null ? allMessages.size() : 0));
            response.put("timestamp", Instant.now().toString());
            // 添加用户信息
            response.put("userInfo", userInfo);

            // 发送消息给请求客户端
            // 对于群聊历史消息，我们使用广播发送给所有用户
            // 这样可以确保消息能够正确到达前端，无论用户ID与会话ID是否匹配
            messagingTemplate.convertAndSend("/topic/messages_loaded", response);
            log.info("已广播历史消息: 消息数量={}", messages.size());
        } catch (Exception e) {
            log.error("加载群聊历史消息失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 广播用户状态更新
     */
    private void broadcastUserStatus() {
        try {
            // 获取在线用户列表
            List<SysUserOnline> onlineUsers = getUserOnlineList();



            // 构建状态更新消息
            JSONObject statusMessage = new JSONObject();
            statusMessage.put("type", "user_status_update");
            statusMessage.put("onlineUsers", onlineUsers);
            statusMessage.put("total", onlineUsers.size());
            statusMessage.put("timestamp", Instant.now().toString());

            // 广播状态更新
            messagingTemplate.convertAndSend(USER_STATUS_TOPIC, statusMessage);
        } catch (Exception e) {
            log.error("广播用户状态更新失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 清理聊天记录
     */
    private void clearChatMessages() {
        try {
            // 删除Redis中的聊天记录
            redisCache.deleteObject(REDIS_GROUP_MESSAGES_KEY);
            log.info("清理聊天记录成功，因为没有在线用户");

            // 广播清理消息给所有客户端
            JSONObject clearMessage = new JSONObject();
            clearMessage.put("type", "messages_cleared");
            clearMessage.put("reason", "没有在线用户");
            clearMessage.put("timestamp", Instant.now().toString());
            messagingTemplate.convertAndSend(GROUP_CHAT_TOPIC, clearMessage);
        } catch (Exception e) {
            log.error("清理聊天记录失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取在线用户列表
     */
    private List<SysUserOnline> getUserOnlineList() {
        // 使用系统中的缓存常量来获取登录token的key
        Collection<String> keys = redisCache.keys(LOGIN_TOKEN_KEY + "*");
        List<SysUserOnline> userOnlineList = new ArrayList<>();
        for (String key : keys) {
            Object cacheObject = redisCache.getCacheObject(key);
            if (cacheObject != null) {
                try {
                    LoginUser user = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), LoginUser.class);
                    if (user != null && user.getUser() != null) {
                        SysUserOnline onlineUser = userOnlineService.loginUserToUserOnline(user);
                        if (onlineUser != null) {
                            userOnlineList.add(onlineUser);
                        }
                    }
                } catch (Exception e) {
                    log.error("解析登录用户信息失败: {}", e.getMessage(), e);
                }
            }
        }
        return userOnlineList;
    }

    /**
     * 提供HTTP接口获取在线用户列表
     */
    @GetMapping("/online_users")
    @ResponseBody
    public List<SysUserOnline> getOnlineUsers() {
        return getUserOnlineList();
    }

}
