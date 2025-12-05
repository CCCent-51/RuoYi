package com.ruoyi.web.controller.endpoint;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.io.IOException;

@Controller
public class TrackerController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // 使用 RuoYi 默认的 JSON 序列化工具
    private final ObjectMapper objectMapper = new ObjectMapper();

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

            System.out.println("收到事件: " + eventType + ", Session: " + sessionId);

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
}