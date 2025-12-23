package com.ruoyi.web.core.config.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.List;

import static com.ruoyi.common.constant.WebSocketConstants.HTTP_IP_KEY;
import static com.ruoyi.common.constant.WebSocketConstants.SESSION_ID_KEY;

@Component
public class TrackerHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TrackerHandshakeInterceptor.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        super.beforeHandshake(request, response, wsHandler, attributes);

        if (request instanceof ServletServerHttpRequest) {
            HttpServletRequest httpServletRequest = ((ServletServerHttpRequest) request).getServletRequest();

            // 1. 获取 IP
            attributes.put(HTTP_IP_KEY, getClientIp(httpServletRequest));

            // 2. 🚨 多维度获取 Session ID
            // 途径 A: URL 参数 (标准做法)
            String sessionId = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst(SESSION_ID_KEY);

            // 途径 B: 如果 URL 没拿到，从 Header 拿 (SockJS 兼容)

            // 途径 C: 从自定义 Header 拿
            if (sessionId == null || sessionId.isEmpty()) {
                sessionId = httpServletRequest.getHeader("X-Session-Id");
            }

            // TrackerHandshakeInterceptor.java
            if (sessionId != null && !sessionId.isEmpty()) {
                attributes.put(SESSION_ID_KEY, sessionId);
                log.info("握手阶段成功识别 ID: {}", sessionId);
            } else {
                // 💡 重点：如果是管理后台（带有 Admin-Token），赋予特殊标识，否则保持为 null 即可
                String cookie = httpServletRequest.getHeader("cookie");
                if (cookie != null && cookie.contains("Admin-Token")) {
                    attributes.put(SESSION_ID_KEY, "ADMIN_CONSOLE");
                } else {
                    // 这里改用 debug，或者干脆不打印，因为我们有兜底方案
                    log.debug("握手阶段未获取到业务 ID，等待消息帧绑定。IP: {}", getClientIp(httpServletRequest));
                }
            }
            return true; // 始终允许握手，不要拦截
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket 握手后发生异常: ", exception);
        }
    }
}