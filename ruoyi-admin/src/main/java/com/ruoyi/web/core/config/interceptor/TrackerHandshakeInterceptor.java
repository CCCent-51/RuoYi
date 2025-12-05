package com.ruoyi.web.core.config.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;

import java.util.List;
import java.util.Map;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class TrackerHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TrackerHandshakeInterceptor.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        // 1. 调用父类方法，确保基本握手流程继续
        boolean success = super.beforeHandshake(request, response, wsHandler, attributes);

        // 2. 尝试从请求 URL 中获取业务 sessionId
        if (request instanceof org.springframework.http.server.ServletServerHttpRequest) {
            
            // 解析 URL 中的查询参数
            String query = request.getURI().getQuery();
            log.info(request.toString());
            log.info(request.getURI().toString());
            if (query != null) {
                // 假设前端通过查询参数 'sessionId' 传递业务 ID
                Map<String, List<String>> parameters = UriComponentsBuilder.fromUriString("?" + query)
                        .build().getQueryParams();
                log.info(parameters.toString());
                        
                List<String> sessionIds = parameters.get("session_id");

                if (sessionIds != null && !sessionIds.isEmpty()) {
                    String businessSessionId = sessionIds.get(0);

                    // 🚨 检查点 2：添加空值检查
                    if (businessSessionId != null && !businessSessionId.equals("null")) {
                        attributes.put("businessSessionId", businessSessionId);
                        System.out.println("✅ WebSocket 握手成功，关联业务 Session ID: " + businessSessionId);
                    } else {
                        System.out.println("⚠️ WebSocket 握手失败，业务 Session ID 为 null/空。");
                    }
                }
            }
        }

        return success;
    }

    // 可以在 afterHandshake 中执行一些清理或记录工作，此处省略
}