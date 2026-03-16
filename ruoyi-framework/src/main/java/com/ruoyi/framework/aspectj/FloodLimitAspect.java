package com.ruoyi.framework.aspectj;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.flood.annotation.FloodLimit;
import com.ruoyi.common.flood.enums.BlockType;
import com.ruoyi.common.flood.enums.LimitStrategy;
import com.ruoyi.common.flood.service.BlackListService;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 防洪限流切面
 *
 * @author ruoyi
 */
@Aspect
@Component
public class FloodLimitAspect {

    private static final Logger log = LoggerFactory.getLogger(FloodLimitAspect.class);

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private BlackListService blackListService;

    // 滑动窗口限流 Lua 脚本
    private static final String SLIDING_WINDOW_SCRIPT =
            "local key = KEYS[1]\n" +
                    "local window = tonumber(ARGV[1])\n" +
                    "local limit = tonumber(ARGV[2])\n" +
                    "local now = tonumber(ARGV[3])\n" +
                    "local start = now - window\n" +
                    "redis.call('ZREMRANGEBYSCORE', key, 0, start)\n" +
                    "local count = redis.call('ZCARD', key)\n" +
                    "if count < limit then\n" +
                    "    redis.call('ZADD', key, now, now)\n" +
                    "    redis.call('EXPIRE', key, window / 1000)\n" +
                    "    return 0\n" +
                    "else\n" +
                    "    return 1\n" +
                    "end";

    // 令牌桶限流 Lua 脚本
    private static final String TOKEN_BUCKET_SCRIPT =
            "local key = KEYS[1]\n" +
                    "local capacity = tonumber(ARGV[1])\n" +
                    "local rate = tonumber(ARGV[2])\n" +
                    "local now = tonumber(ARGV[3])\n" +
                    "local requested = tonumber(ARGV[4])\n" +
                    "local bucket = redis.call('HMGET', key, 'tokens', 'last_time')\n" +
                    "local tokens = tonumber(bucket[1]) or capacity\n" +
                    "local last_time = tonumber(bucket[2]) or now\n" +
                    "local delta = math.max(0, now - last_time)\n" +
                    "local new_tokens = math.min(capacity, tokens + delta * rate / 1000)\n" +
                    "local allowed = new_tokens >= requested\n" +
                    "if allowed then\n" +
                    "    new_tokens = new_tokens - requested\n" +
                    "end\n" +
                    "redis.call('HMSET', key, 'tokens', new_tokens, 'last_time', now)\n" +
                    "redis.call('EXPIRE', key, 60)\n" +
                    "return allowed and 0 or 1";

    @Around("@annotation(floodLimit)")
    public Object around(ProceedingJoinPoint point, FloodLimit floodLimit) throws Throwable {
        String limitKey = buildLimitKey(point, floodLimit);
        String blockKey = limitKey + ":block_count";

        // 检查是否已被封禁
        String dimension = floodLimit.dimension();
        String target = getTargetValue(dimension);
        if (StringUtils.isNotEmpty(target) && blackListService.isInBlackList(target, BlockType.IP)) {
            throw new ServiceException("访问被拒绝：IP 已被封禁");
        }

        boolean limited = false;

        try {
            switch (floodLimit.strategy()) {
                case FIXED_WINDOW:
                    limited = fixedWindowLimit(limitKey, floodLimit);
                    break;
                case SLIDING_WINDOW:
                    limited = slidingWindowLimit(limitKey, floodLimit);
                    break;
                case TOKEN_BUCKET:
                    limited = tokenBucketLimit(limitKey, floodLimit);
                    break;
                case LEAKY_BUCKET:
                    limited = leakyBucketLimit(limitKey, floodLimit);
                    break;
                default:
                    limited = slidingWindowLimit(limitKey, floodLimit);
            }

            if (limited) {
                // 记录限流次数
                Long blockCount = redisTemplate.opsForValue().increment(blockKey);
                redisTemplate.expire(blockKey, floodLimit.timeWindow() * 2, TimeUnit.SECONDS);

                // 检查是否触发自动封禁
                if (floodLimit.autoBlock() && blockCount != null
                        && blockCount >= floodLimit.blockThreshold()) {
                    blackListService.addToBlackList(target, BlockType.IP,
                            "自动封禁：频繁触发限流", floodLimit.blockDuration());
                    redisTemplate.delete(blockKey);
                    throw new ServiceException("访问被拒绝：触发频率限制，IP 已被临时封禁");
                }

                log.warn("触发限流: key={}, strategy={}, dimension={}",
                        limitKey, floodLimit.strategy(), dimension);
                throw new ServiceException(floodLimit.message());
            }

            // 清除限流计数
            redisTemplate.delete(blockKey);

            return point.proceed();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("限流处理异常", e);
            return point.proceed();
        }
    }

    /**
     * 固定窗口限流
     */
    private boolean fixedWindowLimit(String key, FloodLimit floodLimit) {
        String windowKey = key + ":" + (System.currentTimeMillis() / (floodLimit.timeWindow() * 1000));
        Long count = redisTemplate.opsForValue().increment(windowKey);
        if (count != null && count == 1) {
            redisTemplate.expire(windowKey, floodLimit.timeWindow(), TimeUnit.SECONDS);
        }
        return count != null && count > floodLimit.maxCount();
    }

    /**
     * 滑动窗口限流
     */
    private boolean slidingWindowLimit(String key, FloodLimit floodLimit) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(SLIDING_WINDOW_SCRIPT);
        script.setResultType(Long.class);

        List<String> keys = Collections.singletonList(key);
        Long result = redisTemplate.execute(script, keys,
                String.valueOf(floodLimit.timeWindow() * 1000),
                String.valueOf(floodLimit.maxCount()),
                String.valueOf(System.currentTimeMillis()));

        return result != null && result == 1;
    }

    /**
     * 令牌桶限流
     */
    private boolean tokenBucketLimit(String key, FloodLimit floodLimit) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(TOKEN_BUCKET_SCRIPT);
        script.setResultType(Long.class);

        List<String> keys = Collections.singletonList(key);
        Long result = redisTemplate.execute(script, keys,
                String.valueOf(floodLimit.bucketCapacity()),
                String.valueOf(floodLimit.tokenRate()),
                String.valueOf(System.currentTimeMillis()),
                "1");

        return result != null && result == 1;
    }

    /**
     * 漏桶限流（使用 Redis 列表模拟）
     */
    private boolean leakyBucketLimit(String key, FloodLimit floodLimit) {
        // 简化实现：使用固定窗口近似模拟
        return fixedWindowLimit(key + ":leaky", floodLimit);
    }

    /**
     * 构建限流 key
     */
    private String buildLimitKey(ProceedingJoinPoint point, FloodLimit floodLimit) {
        StringBuilder sb = new StringBuilder("flood:limit:");

        // 添加自定义 key
        if (StringUtils.isNotEmpty(floodLimit.key())) {
            sb.append(floodLimit.key()).append(":");
        }

        // 添加维度
        String dimension = floodLimit.dimension();
        sb.append(dimension).append(":");
        sb.append(getTargetValue(dimension)).append(":");

        // 添加方法标识
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        sb.append(method.getDeclaringClass().getSimpleName())
                .append(".")
                .append(method.getName());

        return sb.toString();
    }

    /**
     * 获取限流目标值
     */
    private String getTargetValue(String dimension) {
        switch (dimension.toLowerCase()) {
            case "ip":
                return IpUtils.getIpAddr();
            case "user":
                try {
                    LoginUser loginUser = SecurityUtils.getLoginUser();
                    if (loginUser != null && loginUser.getUser() != null) {
                        return String.valueOf(loginUser.getUser().getUserId());
                    }
                } catch (Exception e) {
                    // 未登录用户
                }
                return "anonymous";
            case "device":
                // 从请求头获取设备标识
                return "unknown_device";
            case "global":
                return "global";
            default:
                return IpUtils.getIpAddr();
        }
    }
}
