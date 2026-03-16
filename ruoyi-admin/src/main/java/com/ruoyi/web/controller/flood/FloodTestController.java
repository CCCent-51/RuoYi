package com.ruoyi.web.controller.flood;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.flood.annotation.FloodLimit;
import com.ruoyi.common.flood.enums.LimitStrategy;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 防洪防御测试控制器
 * 用于测试各种限流和防护功能
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/test/flood")
public class FloodTestController extends BaseController {

    private final AtomicLong requestCounter = new AtomicLong(0);

    /**
     * 测试接口 1: 滑动窗口限流
     * 配置: 10 次/分钟
     */
    @FloodLimit(
            key = "test:sliding",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 10,
            message = "滑动窗口限流：请求过于频繁，请稍后再试"
    )
    @GetMapping("/sliding")
    public AjaxResult testSlidingWindow() {
        long count = requestCounter.incrementAndGet();
        Map<String, Object> data = new HashMap<>();
        data.put("message", "滑动窗口限流测试通过");
        data.put("requestCount", count);
        data.put("timestamp", System.currentTimeMillis());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 2: 令牌桶限流
     * 配置: 容量 10, 速率 2/秒
     */
    @FloodLimit(
            key = "test:token",
            strategy = LimitStrategy.TOKEN_BUCKET,
            bucketCapacity = 10,
            tokenRate = 2,
            message = "令牌桶限流：令牌不足，请稍后再试"
    )
    @GetMapping("/token")
    public AjaxResult testTokenBucket() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "令牌桶限流测试通过");
        data.put("timestamp", System.currentTimeMillis());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 3: 自动封禁
     * 配置: 5 次/分钟, 触发 3 次自动封禁 5 分钟
     */
    @FloodLimit(
            key = "test:auto-block",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 5,
            autoBlock = true,
            blockThreshold = 3,
            blockDuration = 300,
            message = "自动封限流：触发自动封禁"
    )
    @GetMapping("/auto-block")
    public AjaxResult testAutoBlock() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "自动封禁测试通过");
        data.put("timestamp", System.currentTimeMillis());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 4: 固定窗口限流
     * 配置: 20 次/分钟
     */
    @FloodLimit(
            key = "test:fixed",
            strategy = LimitStrategy.FIXED_WINDOW,
            timeWindow = 60,
            maxCount = 20,
            message = "固定窗口限流：请求过于频繁"
    )
    @GetMapping("/fixed")
    public AjaxResult testFixedWindow() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "固定窗口限流测试通过");
        data.put("timestamp", System.currentTimeMillis());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 5: 无限流（对照组）
     */
    @GetMapping("/no-limit")
    public AjaxResult testNoLimit() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "无限流测试接口");
        data.put("timestamp", System.currentTimeMillis());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 6: 获取当前 IP
     */
    @GetMapping("/ip")
    public AjaxResult getIp(@RequestHeader(value = "X-Real-IP", required = false) String realIp,
                            @RequestHeader(value = "X-Forwarded-For", required = false) String forwardedFor,
                            @RequestHeader(value = "X-Forwarded-For", required = false) String xForwardedFor,
                            @RequestHeader(value = "Proxy-Client-IP", required = false) String proxyClientIp,
                            @RequestHeader(value = "WL-Proxy-Client-IP", required = false) String wlProxyClientIp) {
        Map<String, Object> data = new HashMap<>();
        data.put("X-Real-IP", realIp);
        data.put("X-Forwarded-For", forwardedFor);
        data.put("Proxy-Client-IP", proxyClientIp);
        data.put("WL-Proxy-Client-IP", wlProxyClientIp);
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 7: 获取 User-Agent
     */
    @GetMapping("/user-agent")
    public AjaxResult getUserAgent(@RequestHeader(value = "User-Agent", required = false) String userAgent) {
        Map<String, Object> data = new HashMap<>();
        data.put("User-Agent", userAgent);
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 8: 模拟慢请求
     */
    @FloodLimit(
            key = "test:slow",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 5,
            message = "慢请求限流"
    )
    @GetMapping("/slow")
    public AjaxResult testSlowRequest(@RequestParam(defaultValue = "1000") long delay) throws InterruptedException {
        Thread.sleep(delay);
        Map<String, Object> data = new HashMap<>();
        data.put("message", "慢请求测试通过");
        data.put("delay", delay);
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 9: 测试参数限流
     */
    @FloodLimit(
            key = "test:param",
            strategy = LimitStrategy.SLIDING_WINDOW,
            timeWindow = 60,
            maxCount = 3,
            message = "参数限流"
    )
    @GetMapping("/param")
    public AjaxResult testParamLimit(@RequestParam String id) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "参数限流测试通过");
        data.put("id", id);
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 10: 健康检查
     */
    @GetMapping("/health")
    public AjaxResult health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", System.currentTimeMillis());
        data.put("requestCount", requestCounter.get());
        return AjaxResult.success(data);
    }

    /**
     * 测试接口 11: 重置计数器
     */
    @PostMapping("/reset")
    public AjaxResult resetCounter() {
        requestCounter.set(0);
        Map<String, Object> data = new HashMap<>();
        data.put("message", "计数器已重置");
        return AjaxResult.success(data);
    }
}
