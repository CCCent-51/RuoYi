package com.ruoyi.web.core.config.interceptor;

import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.service.BlackListService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

import static com.ruoyi.common.constant.WebSocketConstants.*;

@Component
public class TrackerHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(TrackerHandshakeInterceptor.class);

    @Autowired
    private BlackListService blackListService;

    @Value("${flood.prevention.enabled:true}")
    private boolean floodPreventionEnabled;

    @Value("${flood.prevention.ip-blacklist.enabled:true}")
    private boolean ipBlacklistEnabled;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest) {
            HttpServletRequest httpServletRequest = ((ServletServerHttpRequest) request).getServletRequest();

            String clientIp = getClientIp(httpServletRequest);

            if (floodPreventionEnabled && ipBlacklistEnabled) {
                if (blackListService.isInBlackList(clientIp, BlockType.IP)) {
                    log.warn("WebSocket 握手拦截：IP {} 在黑名单中，拒绝连接", clientIp);
                    return false;
                }
            }

            super.beforeHandshake(request, response, wsHandler, attributes);

            attributes.put(HTTP_IP_KEY, clientIp);

            attributes.put(DOMAIN_URL, getDomainUrl(httpServletRequest));

            String userAgent = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst(USER_AGENT_KEY);
            if (userAgent == null || userAgent.isEmpty()) {
                userAgent = httpServletRequest.getHeader("user-agent");
            }
            attributes.put(USER_AGENT_KEY, userAgent);

            String sessionId = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst(SESSION_ID_KEY);
            if (sessionId == null || sessionId.isEmpty()) {
                sessionId = httpServletRequest.getHeader("X-Session-Id");
            }

            if (sessionId != null && !sessionId.isEmpty()) {
                attributes.put(SESSION_ID_KEY, sessionId);
                log.info("握手阶段成功识别 ID: {}", sessionId);
            } else {
                String cookie = httpServletRequest.getHeader("cookie");
                if (cookie != null && cookie.contains("Admin-Token")) {
                    attributes.put(SESSION_ID_KEY, "ADMIN_CONSOLE");
                } else {
                    log.debug("握手阶段未获取到业务 ID，等待消息帧绑定。IP: {}", clientIp);
                }
            }
            return true;
        }
        return super.beforeHandshake(request, response, wsHandler, attributes);
    }

    private String getDomainUrl(HttpServletRequest httpServletRequest) {
        // 优先从反向代理头信息中获取（更可靠）
        String domain = httpServletRequest.getHeader("X-Forwarded-Host");

        if (domain == null || domain.isEmpty()) {
            domain = httpServletRequest.getHeader("X-Original-Host");
        }

        if (domain == null || domain.isEmpty()) {
            domain = httpServletRequest.getHeader("Host");
        }

        if (domain == null || domain.isEmpty()) {
            domain = httpServletRequest.getServerName();
        }

        // 清理域名：去除端口和多余内容
        if (domain != null) {
            // 处理多个域名的情况（如负载均衡）
            if (domain.contains(",")) {
                domain = domain.split(",")[0].trim();
            }
            // 去除端口号
//            if (domain.contains(":")) {
//                domain = domain.split(":")[0];
//            }
        }

        return (domain != null && !domain.isEmpty()) ? domain : "unknown-domain";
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