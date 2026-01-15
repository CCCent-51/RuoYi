package com.ruoyi.web.aop;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.OperLog;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.system.domain.SysControlLog;
import com.ruoyi.system.service.SysControlLogService;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.ruoyi.common.constant.WebSocketConstants.*;

@Aspect
@Component
public class WebLogAspect {
    private static final Logger log = LoggerFactory.getLogger(WebLogAspect.class);

    @Autowired
    private SysControlLogService sysControlLogService;

    // 核心：缓存WebSocket首次访问的会话ID，避免重复记录（ConcurrentHashMap保证线程安全）
    private static final Map<String, Boolean> WS_FIRST_ACCESS_CACHE = new ConcurrentHashMap<>();

    @Pointcut("@annotation(com.ruoyi.common.annotation.OperLog)")
    public void webLogPointcut() {
    }

    @Around("webLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 初始化默认值
        String requestUrl = "Unknown";
        String requestMethod = "Unknown";
        String clientIp = "Unknown";
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        String username = "匿名用户";
        String operDesc = "";
        String operType = "";
        // WebSocket会话ID（用于判断是否首次访问）
        String wsSessionId = null;
        String userAgent = null;
        // 标记：是否需要保存日志（默认需要，WebSocket非首次访问时置为false）
        boolean needSaveLog = true;

        log.info("AOP 切面触发，目标方法：{}.{}", className, methodName);

        // 1. 处理 HTTP 请求场景
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            try {
                HttpServletRequest request = attributes.getRequest();
                requestUrl = request.getRequestURL().toString();
                requestMethod = request.getMethod();
                clientIp = IpUtils.getIpAddr(request);
            } catch (Exception e) {
                log.warn("解析 HTTP 请求上下文失败: {}", e.getMessage());
            }
        } else {
            // 2. WebSocket 场景：解析 SimpMessageHeaderAccessor 获取 IP/会话ID
            Map<String, String> wsInfo = getWebSocketInfo(joinPoint);
            clientIp = wsInfo.get(HTTP_IP_KEY);
            wsSessionId = wsInfo.get(SESSION_ID_KEY);
            userAgent = wsInfo.get(USER_AGENT_KEY);
            requestUrl = wsInfo.get(DOMAIN_URL);
            requestMethod = "WEBSOCKET";

            // 核心逻辑：判断WebSocket是否为首次访问，非首次则不保存日志
            if (StringUtils.isNotBlank(wsSessionId)) {
                if (WS_FIRST_ACCESS_CACHE.containsKey(wsSessionId)) {
                    // 非首次访问，标记不保存日志
                    needSaveLog = false;
                    log.debug("WebSocket会话[{}]非首次访问，跳过日志存储", wsSessionId);
                } else {
                    // 首次访问，缓存会话ID（后续访问不再存储）
                    WS_FIRST_ACCESS_CACHE.put(wsSessionId, true);
                    log.debug("WebSocket会话[{}]首次访问，将存储日志", wsSessionId);
                }
            } else {
                // 无法获取WebSocket会话ID，默认不保存（避免无效日志）
                needSaveLog = false;
                log.debug("无法获取WebSocket会话ID，跳过日志存储");
            }
        }

        // 3. 获取登录用户
        try {
            SysUser loginUser = SecurityUtils.getLoginUser().getUser();
            username = loginUser.getUserName();
        } catch (Exception e) {
            log.debug("未获取到登录用户（匿名访问/WS 连接）");
        }

        // 4. 获取 @OperLog 注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);
        if (operLog != null) {
            operDesc = operLog.value();
            operType = String.valueOf(operLog.type().ordinal());
        }

        // 5. 解析请求参数
        String requestParams = getRequestParams(joinPoint);

        // 前置日志打印（仅调试用，不影响存储逻辑）
        log.info("===== 请求开始 =====");
        log.info("操作描述: {}", operDesc);
        log.info("操作类型: {}", operType);
        log.info("请求URL/WS标识: {}", requestUrl);
        log.info("请求方式: {}", requestMethod);
        log.info("客户端IP: {}", clientIp);
        log.info("user-agent: {}", userAgent);
        log.info("操作用户: {}", username);
        log.info("目标方法: {}.{}", className, methodName);
        log.info("请求参数: {}", requestParams);
        if (!needSaveLog) {
            log.info("本次请求无需保存日志（WebSocket非首次访问）");
        }

        Object result = null;
        String exceptionMsg = "";
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            return result;
        } catch (Throwable throwable) {
            // 捕获异常信息
            exceptionMsg = throwable.getMessage();
            log.error("目标方法执行异常", throwable);
            throw throwable;
        } finally {
            // 后置处理
            long costTime = System.currentTimeMillis() - startTime;
            String responseResult = result == null ? "无" : JSON.toJSONString(result);

            // 后置日志打印
            log.info("响应结果: {}", responseResult);
            log.info("异常信息: {}", exceptionMsg);
            log.info("执行耗时: {}ms", costTime);
            log.info("===== 请求结束 =====\n");

            // 关键：仅当需要保存日志时，才异步存储（过滤WebSocket非首次访问）
            if (needSaveLog) {
                saveOperLogToDb(operDesc, operType, requestUrl, clientIp, username,
                        requestParams, exceptionMsg, wsSessionId, userAgent);
            }
        }
    }

    /**
     * 解析 WebSocket 场景下的客户端IP和会话ID（统一返回Map，便于扩展）
     */
    private Map<String, String> getWebSocketInfo(ProceedingJoinPoint joinPoint) {
        Map<String, String> wsInfoMap = new HashMap<>(2);
        wsInfoMap.put(HTTP_IP_KEY, "Unknown");
        wsInfoMap.put(SESSION_ID_KEY, "");
        wsInfoMap.put(USER_AGENT_KEY, "");
        wsInfoMap.put(DOMAIN_URL, "");

        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof SimpMessageHeaderAccessor) {
                SimpMessageHeaderAccessor accessor = (SimpMessageHeaderAccessor) arg;
                // 1. 获取WebSocket会话ID（核心：用于判断首次访问）
                if (accessor.getSessionAttributes() != null) {
                    String sessionId = (String) accessor.getSessionAttributes().get(SESSION_ID_KEY);
                    wsInfoMap.put(SESSION_ID_KEY, sessionId);

                    String userAgent = (String) accessor.getSessionAttributes().get(USER_AGENT_KEY);
                    wsInfoMap.put(USER_AGENT_KEY, userAgent);

                    String domainUrl = (String) accessor.getSessionAttributes().get(DOMAIN_URL);
                    wsInfoMap.put(DOMAIN_URL, domainUrl);
                    // 2. 从WS会话获取客户端IP
                    String ip = (String) accessor.getSessionAttributes().get(HTTP_IP_KEY);
                    if (ObjectUtils.isNotEmpty(ip)) {
                        wsInfoMap.put(HTTP_IP_KEY, ip);
                        return wsInfoMap;
                    }
                }

                // 3. 兼容反向代理场景的IP获取
                String xRealIp = accessor.getFirstNativeHeader("X-Real-IP");
                if (StringUtils.isNotBlank(xRealIp)) {
                    wsInfoMap.put(HTTP_IP_KEY, xRealIp.trim());
                    return wsInfoMap;
                }
                String xForwardedFor = accessor.getFirstNativeHeader("X-Forwarded-For");
                if (StringUtils.isNotBlank(xForwardedFor)) {
                    wsInfoMap.put(HTTP_IP_KEY, xForwardedFor.split(",")[0].trim());
                    return wsInfoMap;
                }
            }

            // 兼容 JSON 格式参数的 IP 解析（备用方案）
            try {
                if (arg != null) {
                    JSONObject from = JSONObject.parseObject(JSONObject.toJSONString(arg));
                    String ip = from.getString("ip");
                    if (StringUtils.isBlank(ip)) {
                        ip = from.getString("clientIp");
                    }
                    if (StringUtils.isNotBlank(ip)) {
                        wsInfoMap.put(HTTP_IP_KEY, ip);
                    }
                    // 兼容从参数中获取会话ID
                    String sessionId = from.getString("session_id");
                    if (StringUtils.isNotBlank(sessionId)) {
                        wsInfoMap.put(SESSION_ID_KEY, sessionId);
                    }
                }
            } catch (Exception e) {
                log.debug("解析 WS 参数 IP/会话ID 失败", e);
            }
        }
        return wsInfoMap;
    }

    /**
     * 处理请求参数：排除文件/HTTP/WS 上下文对象，避免无效参数记录
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "无";
        }

        Map<String, Object> paramMap = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            // 排除无需记录的对象类型
            if (arg instanceof MultipartFile) {
                paramMap.put("文件" + (i + 1), ((MultipartFile) arg).getOriginalFilename());
            } else if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) {
                continue;
            } else if (arg instanceof SimpMessageHeaderAccessor) {
                continue;
            } else {
                paramMap.put("参数" + (i + 1), arg);
            }
        }
        return JSON.toJSONString(paramMap);
    }

    /**
     * 异步保存日志到 SysControlLog 表（完全适配优化后实体类，仅保存必要信息）
     * 仅记录：首次访问（HTTP全部记录 + WebSocket首次访问）
     */
    @Async
    public void saveOperLogToDb(String operDesc, String operType, String domainUrl,
                                String clientIp, String username, String requestParams,
                                String exceptionMsg, String wsSessionId, String userAgent) {
        try {
            SysControlLog operLog = new SysControlLog();
            // 适配 SysControlLog 实体类字段（完全对齐表结构）
            operLog.setTitle(StringUtils.isNotBlank(operDesc) ? operDesc : "系统访问日志");
            operLog.setBusinessType(StringUtils.isNotBlank(operType) ? operType : "DEFAULT");
            operLog.setDomainUrl(domainUrl); // 替换原无效的 operUrl，对应表字段 domain_url
            operLog.setOperIp(clientIp);
            operLog.setUserAgent(userAgent); // 若需获取UserAgent，可从WS/HTTP上下文补充，此处默认值
            operLog.setClientInfo(buildClientInfo(username, wsSessionId, requestParams)); // 封装客户端扩展信息
            operLog.setIsInterception(0); // 默认未拦截（拦截场景可在业务中手动修改）
            operLog.setInterceptionMessage(""); // 无拦截时为空
            // operTime 无需手动赋值，表默认 CURRENT_TIMESTAMP，实体类对应字段会自动填充

            // 若存在异常，记录到拦截信息中（适配表结构）
            if (StringUtils.isNotBlank(exceptionMsg)) {
                operLog.setIsInterception(1);
                operLog.setInterceptionMessage(StringUtils.substring(exceptionMsg, 0, 255)); // 避免超长
            }

            // 保存日志（注意：需确保 HaiLogService.saveLog 方法参数为 SysControlLog）
            sysControlLogService.saveSysControlLog(operLog);
            log.debug("日志已异步保存到 sys_control_log 表，IP: {}，会话ID: {}", clientIp, wsSessionId);
        } catch (Exception e) {
            log.error("保存 sys_control_log 日志失败", e);
        }
    }

    /**
     * 构建客户端扩展信息（JSON格式，适配 client_info 字段）
     */
    private String buildClientInfo(String username, String wsSessionId, String requestParams) {
        JSONObject clientInfoJson = new JSONObject();
        clientInfoJson.put("operName", username);
        clientInfoJson.put("wsSessionId", wsSessionId);
        clientInfoJson.put("requestParams", requestParams);
        clientInfoJson.put("createTime", new Date());
        return clientInfoJson.toJSONString();
    }
}