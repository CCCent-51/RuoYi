package com.ruoyi.web.aop;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.OperLog;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.system.domain.HaiLog;
import com.ruoyi.system.service.HaiLogService;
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

import static com.ruoyi.common.constant.WebSocketConstants.HTTP_IP_KEY;

@Aspect
@Component
public class WebLogAspect {
    private static final Logger log = LoggerFactory.getLogger(WebLogAspect.class);

    @Autowired
    private HaiLogService haiLogService;

    @Pointcut("execution(* com.ruoyi.web.controller..*.*(..)) || @annotation(com.ruoyi.common.annotation.OperLog)")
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
            // 2. WebSocket 场景：解析 SimpMessageHeaderAccessor 获取 IP/标识
            clientIp = getWebSocketClientIp(joinPoint);
            requestUrl = "WS://" + clientIp + "/" + className + "." + methodName;
            requestMethod = "WEBSOCKET";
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
            operType = operLog.type();
        }

        // 5. 解析请求参数
        String requestParams = getRequestParams(joinPoint);

        // 前置日志打印
        log.info("===== 请求开始 =====");
        log.info("操作描述: {}", operDesc);
        log.info("操作类型: {}", operType);
        log.info("请求URL/WS标识: {}", requestUrl);
        log.info("请求方式: {}", requestMethod);
        log.info("客户端IP: {}", clientIp);
        log.info("操作用户: {}", username);
        log.info("目标方法: {}.{}", className, methodName);
        log.info("请求参数: {}", requestParams);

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

            // 异步保存日志到数据库
            saveOperLogToDb(operDesc, operType, requestUrl, requestMethod, clientIp, username,
                    requestParams, responseResult, exceptionMsg, costTime);
        }
    }

    /**
     * 解析 WebSocket 场景下的客户端 IP
     */
    private String getWebSocketClientIp(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof SimpMessageHeaderAccessor) {
                SimpMessageHeaderAccessor accessor = (SimpMessageHeaderAccessor) arg;
                // 1. 从 WS 会话获取直连 IP
                if (accessor.getSessionAttributes() != null) {
                    String ip = (String) ((SimpMessageHeaderAccessor) arg).getSessionAttributes().get(HTTP_IP_KEY);
                    if (ObjectUtils.isNotEmpty(ip)) {
                        return ip;
                    }
                }
                // 2. 兼容反向代理场景
                String xRealIp = accessor.getFirstNativeHeader("X-Real-IP");
                if (xRealIp != null && !xRealIp.isEmpty()) {
                    return xRealIp.trim();
                }
                String xForwardedFor = accessor.getFirstNativeHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
            }
            // 兼容 JSON 格式参数的 IP 解析
            try {
                if (arg != null) {
                    JSONObject from = JSONObject.from(arg);
                    if (ObjectUtils.isNotEmpty(from.get("ip")) || ObjectUtils.isNotEmpty(from.get("clientIp"))) {
                        String ip = from.getString("ip");
                        if (StringUtils.isBlank(ip)) {
                            ip = from.getString("clientIp");
                        }
                        return StringUtils.isNotBlank(ip) ? ip : "Unknown";
                    }
                }
            } catch (Exception e) {
                log.debug("解析 WS 参数 IP 失败", e);
            }
        }
        return "Unknown";
    }

    /**
     * 处理请求参数：排除文件/HTTP/WS 上下文对象
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "无";
        }

        Map<String, Object> paramMap = new HashMap<>();
        for (Object arg : args) {
            // 排除无需记录的对象类型
            if (arg instanceof MultipartFile) {
                paramMap.put("文件", ((MultipartFile) arg).getOriginalFilename());
            } else if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) {
                continue;
            } else if (arg instanceof SimpMessageHeaderAccessor) {
                continue;
            } else {
                paramMap.put("参数", arg);
            }
        }
        return JSON.toJSONString(paramMap);
    }

    /**
     * 异步保存日志到 HaiLog 表（修复 page 参数解析逻辑）
     */
    @Async
    public void saveOperLogToDb(String operDesc, String operType, String requestUrl, String requestMethod,
                                String clientIp, String username, String requestParams, String responseResult,
                                String exceptionMsg, long costTime) {

        // 安全解析 page 参数（核心修复）
        String page = "Unknown"; // 默认值
        try {
            if (StringUtils.isNotBlank(requestParams) && !"无".equals(requestParams)) {
                // 1. 移除转义字符，解析为 JSON 对象
                String cleanParams = requestParams.replaceAll("\\\\", "");
                JSONObject paramJson = JSON.parseObject(cleanParams);

                // 2. 优先从 "参数" 节点获取（对应 getRequestParams 中的封装）
                Object paramObj = paramJson.get("参数");
                if (paramObj != null) {
                    // 兼容 WebSocket 的 JSON 字符串参数（TrackerController 的 message 参数）
                    if (paramObj instanceof String) {
                        try {
                            JSONObject wsJson = JSON.parseObject((String) paramObj);
                            page = wsJson.getString("page"); // WS 场景直接获取 page
                        } catch (Exception e) {
                            log.debug("WS 参数非 JSON 格式，无法解析 page", e);
                        }
                    } else if (paramObj instanceof JSONObject) {
                        // HTTP 场景 JSON 参数
                        JSONObject httpJson = (JSONObject) paramObj;
                        page = httpJson.getString("page");
                    }
                }

                // 3. 兼容直接平铺的 page 参数
                if (StringUtils.isBlank(page)) {
                    page = paramJson.getString("page");
                }

                // 4. 最终判空，确保不会为 null
                if (StringUtils.isBlank(page)) {
                    page = "Unknown";
                }
            }
        } catch (Exception e) {
            log.warn("解析 page 参数失败，使用默认值: {}", e.getMessage());
            page = "Unknown"; // 解析失败时使用默认值，避免异常
        }

        try {
            HaiLog operLog = new HaiLog();
            operLog.setTitle(operDesc);
            operLog.setBusinessType(operType);
            operLog.setOperUrl(requestUrl);
            operLog.setRequestMethod(requestMethod);
            operLog.setOperIp(clientIp);
            operLog.setOperName(username);
            operLog.setOperParam(requestParams);
            operLog.setJsonResult(responseResult);
            operLog.setErrorMsg(exceptionMsg);
            operLog.setCostTime(costTime + "ms");
            operLog.setOperTime(new Date());
            operLog.setPage(page); // 赋值解析后的 page

            // 保存日志
            haiLogService.saveLog(operLog);
            log.debug("日志已异步保存到 HaiLog 表，会话IP: {}", clientIp);
        } catch (Exception e) {
            log.error("保存 HaiLog 日志失败", e);
        }
    }
}