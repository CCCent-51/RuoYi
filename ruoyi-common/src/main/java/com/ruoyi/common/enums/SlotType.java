package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 代码位类型枚举
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public enum SlotType
{
    NATIVE("N", "原生");

    private final String code;
    private final String name;

    SlotType(String code, String name)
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
     * @param code 代码位类型代码
     * @return 代码位类型名称
     */
    public static String getNameByCode(String code)
    {
        for (SlotType type : SlotType.values())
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
     * @param code 代码位类型代码
     * @return 代码位类型枚举
     */
    public static SlotType getByCode(String code)
    {
        for (SlotType type : SlotType.values())
        {
            if (type.getCode().equals(code))
            {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有代码位类型映射（code -> name）
     * 
     * @return 代码位类型映射
     */
    public static Map<String, String> getAllSlotTypes()
    {
        Map<String, String> map = new HashMap<>();
        for (SlotType type : SlotType.values())
        {
            map.put(type.getCode(), type.getName());
        }
        return map;
    }
}

