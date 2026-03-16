package com.ruoyi.common.flood.annotation;

import com.ruoyi.common.flood.enums.LimitStrategy;

import java.lang.annotation.*;

/**
 * 防洪限流注解
 * 功能：提供多维度、多策略的限流控制
 *
 * @author ruoyi
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FloodLimit {

    /**
     * 限流标识
     */
    String key() default "";

    /**
     * 限流策略
     */
    LimitStrategy strategy() default LimitStrategy.SLIDING_WINDOW;

    /**
     * 限流时间窗口（秒）
     */
    int timeWindow() default 60;

    /**
     * 限流次数
     */
    int maxCount() default 100;

    /**
     * 限流维度：ip / user / device / global
     */
    String dimension() default "ip";

    /**
     * 提示消息
     */
    String message() default "访问过于频繁，请稍后再试";

    /**
     * 是否自动封禁（超过阈值后自动加入黑名单）
     */
    boolean autoBlock() default false;

    /**
     * 自动封禁阈值（连续触发限流次数）
     */
    int blockThreshold() default 10;

    /**
     * 自动封禁时长（秒）
     */
    long blockDuration() default 3600;

    /**
     * 令牌桶容量（仅 TOKEN_BUCKET 策略有效）
     */
    int bucketCapacity() default 100;

    /**
     * 令牌生成速率（每秒，仅 TOKEN_BUCKET 策略有效）
     */
    int tokenRate() default 10;
}
