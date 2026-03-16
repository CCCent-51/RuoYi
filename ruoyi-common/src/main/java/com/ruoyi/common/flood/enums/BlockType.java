package com.ruoyi.common.flood.enums;

/**
 * 封禁类型枚举
 *
 * @author ruoyi
 */
public enum BlockType {
    /**
     * IP 封禁
     */
    IP("ip"),

    /**
     * 用户封禁
     */
    USER("user"),

    /**
     * 设备封禁
     */
    DEVICE("device"),

    /**
     * 账号封禁
     */
    ACCOUNT("account");

    private final String code;

    BlockType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
