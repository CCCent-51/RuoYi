package com.ruoyi.common.flood.enums;

/**
 * 限流策略枚举
 *
 * @author ruoyi
 */
public enum LimitStrategy {
    /**
     * 固定窗口
     */
    FIXED_WINDOW("fixed_window"),

    /**
     * 滑动窗口
     */
    SLIDING_WINDOW("sliding_window"),

    /**
     * 令牌桶
     */
    TOKEN_BUCKET("token_bucket"),

    /**
     * 漏桶
     */
    LEAKY_BUCKET("leaky_bucket");

    private final String code;

    LimitStrategy(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
