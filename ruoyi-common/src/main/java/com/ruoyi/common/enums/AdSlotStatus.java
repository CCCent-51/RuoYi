package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 广告位状态枚举
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public enum AdSlotStatus
{
    ENABLED("0", "启用"),
    DISABLED("1", "未启用");

    private final String code;
    private final String name;

    AdSlotStatus(String code, String name)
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
     * @param code 状态代码
     * @return 状态名称
     */
    public static String getNameByCode(String code)
    {
        for (AdSlotStatus status : AdSlotStatus.values())
        {
            if (status.getCode().equals(code))
            {
                return status.getName();
            }
        }
        return code;
    }

    /**
     * 根据code获取枚举
     * 
     * @param code 状态代码
     * @return 状态枚举
     */
    public static AdSlotStatus getByCode(String code)
    {
        for (AdSlotStatus status : AdSlotStatus.values())
        {
            if (status.getCode().equals(code))
            {
                return status;
            }
        }
        return null;
    }

    /**
     * 获取所有状态映射（code -> name）
     * 
     * @return 状态映射
     */
    public static Map<String, String> getAllStatuses()
    {
        Map<String, String> map = new HashMap<>();
        for (AdSlotStatus status : AdSlotStatus.values())
        {
            map.put(status.getCode(), status.getName());
        }
        return map;
    }
}

