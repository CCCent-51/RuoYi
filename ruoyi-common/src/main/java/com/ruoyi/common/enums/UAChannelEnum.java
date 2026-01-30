package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 推广渠道枚举
 * 
 * 说明：
 *  - code 为渠道ID（对外/存储使用的码值）
 *  - desc 为渠道中文描述
 * 
 * @author ruoyi
 * @date 2025-01-30
 */
public enum UAChannelEnum
{
    /** 商推-hap-荣耀渠道 */
    STZNHAPHN("stznhaphn", "商推-hap-荣耀渠道");

    private final String code;
    private final String desc;

    UAChannelEnum(String code, String desc)
    {
        this.code = code;
        this.desc = desc;
    }

    public String getCode()
    {
        return code;
    }

    public String getDesc()
    {
        return desc;
    }

    /**
     * 根据渠道ID获取枚举
     *
     * @param code 渠道ID
     * @return 枚举值，未匹配到返回 null
     */
    public static UAChannelEnum fromCode(String code)
    {
        if (code == null || code.trim().isEmpty())
        {
            return null;
        }
        for (UAChannelEnum e : values())
        {
            if (e.code.equals(code.trim()))
            {
                return e;
            }
        }
        return null;
    }

    /**
     * 判断渠道ID是否合法
     *
     * @param code 渠道ID
     * @return true表示合法，false表示非法
     */
    public static boolean isValid(String code)
    {
        return fromCode(code) != null;
    }

    /**
     * 获取所有渠道映射
     *
     * @return 渠道ID到描述的映射
     */
    public static Map<String, String> getAllChannels()
    {
        Map<String, String> map = new HashMap<>();
        for (UAChannelEnum e : values())
        {
            map.put(e.getCode(), e.getDesc());
        }
        return map;
    }
}

