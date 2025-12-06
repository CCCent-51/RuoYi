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

/**
 * WebSocket 握手拦截器，用于在连接建立前获取客户端 IP 地址和业务 Session ID。
 * 继承自 HttpSessionHandshakeInterceptor，可将 HTTP Session 属性复制到 WebSocket Session。
 */
@Component
public class TrackerHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TrackerHandshakeInterceptor.class);

    // 存储 IP 地址的 Session 属性名
    public static final String HTTP_IP_KEY = "client-ip";
    // 存储 Session ID 的 Session 属性名
    public static final String SESSION_ID_KEY = "session-id";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        // 1. 调用父类方法，确保 HTTP Session 属性被复制
        // 注意：父类方法的返回结果将决定握手是否继续
        boolean success = super.beforeHandshake(request, response, wsHandler, attributes);
        if (!success) {
            return false;
        }

        // 2. 只有在 HTTP 请求中才能获取 IP 和查询参数
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            HttpServletRequest httpServletRequest = servletRequest.getServletRequest();

            // 2.1 🚨 核心逻辑：获取客户端 IP 地址
            String clientIp = getClientIp(httpServletRequest);
            attributes.put(HTTP_IP_KEY, clientIp);

            // 2.2 核心逻辑：安全解析 URL 中的查询参数
            // ----------------------------------------------------
            // 使用 UriComponentsBuilder 解析请求 URI，更安全可靠
            String sessionId = UriComponentsBuilder.fromUri(request.getURI())
                    .build()
                    .getQueryParams()
                    .getFirst("session_id"); // 匹配前端 JS 中传递的 session_id

            if (sessionId != null && !sessionId.trim().isEmpty() && !sessionId.equalsIgnoreCase("null")) {
                // 存储业务 Session ID 到 WebSocket Session Attributes
                attributes.put(SESSION_ID_KEY, sessionId);
                log.info("✅ WebSocket 握手成功。IP: {}, Session ID: {}", clientIp, sessionId);
            } else {
                log.warn("⚠️ WebSocket 握手继续，但无法获取有效的业务 Session ID。IP: {}", clientIp);
                // 即使 Session ID 缺失，我们仍允许握手继续，但记录警告
            }
        } else {
            // 非 ServletServerHttpRequest (例如测试环境)
            log.warn("WebSocket 握手在非 Servlet 环境中执行。无法获取 IP 和 Session ID。");
        }

        return true; // 保持返回 true，允许握手继续
    }

    /**
     * 辅助方法：获取客户端真实 IP 地址，考虑代理转发
     * 优化了 IP 获取逻辑，优先考虑 X-Forwarded-For 等代理头部。
     */
    private String getClientIp(HttpServletRequest request) {
        // 常见代理头列表
        final String[] IP_HEADER_CANDIDATES = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String header : IP_HEADER_CANDIDATES) {
            String ip = request.getHeader(header);
            if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
                // 对于 X-Forwarded-For，可能有多个 IP，第一个通常是客户端真实 IP
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        // 如果所有代理头都缺失，使用 getRemoteAddr
        String remoteAddr = request.getRemoteAddr();
        // 处理 IPv6 本地地址和 IPv4 本地地址
        if (remoteAddr != null && (remoteAddr.equals("0:0:0:0:0:0:0:1") || remoteAddr.equals("127.0.0.1"))) {
            return "127.0.0.1";
        }
        return remoteAddr;
    }

    // afterHandshake 可选地用于记录握手完成等信息

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket 握手完成后出现异常: {}", exception.getMessage());
        } else {
            log.debug("WebSocket 握手完成。");
        }
        super.afterHandshake(request, response, wsHandler, exception);
    }
}