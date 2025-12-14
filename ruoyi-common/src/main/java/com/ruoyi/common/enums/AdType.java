package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 广告类型枚举
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public enum AdType
{
    BANNER("B", "Banner"),
    NATIVE("N", "信息流广告"),
    SPLASH("S", "开屏广告"),
    REWARDED("R", "激励视频广告"),
    INTERSTITIAL("I", "插屏广告"),
    MUTUAL("M", "互推盒子广告");

    private final String code;
    private final String name;

    AdType(String code, String name)
    {
        this.code = code;
        this.name = name;
    }

    public String getCode()
    {
        return code;
    }

    public String getName()
    {
        return name;
    }

    /**
     * 根据code获取名称
     * 
     * @param code 广告类型代码
     * @return 广告类型名称
     */
    public static String getNameByCode(String code)
    {
        for (AdType type : AdType.values())
        {
            if (type.getCode().equals(code))
            {
                return type.getName();
            }
        }
        return code;
    }

    /**
     * 根据code获取枚举
     * 
     * @param code 广告类型代码
     * @return 广告类型枚举
     */
    public static AdType getByCode(String code)
    {
        for (AdType type : AdType.values())
        {
            if (type.getCode().equals(code))
            {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有广告类型映射（code -> name）
     * 
     * @return 广告类型映射
     */
    public static Map<String, String> getAllAdTypes()
    {
        Map<String, String> map = new HashMap<>();
        for (AdType type : AdType.values())
        {
            map.put(type.getCode(), type.getName());
        }
        return map;
    }
}

