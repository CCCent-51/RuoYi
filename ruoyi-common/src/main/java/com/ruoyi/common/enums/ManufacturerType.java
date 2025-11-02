package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 厂商类型枚举
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public enum ManufacturerType
{
    HONOR("1", "荣耀"),
    VIVO("2", "VIVO"),
    HUAWEI("3", "华为"),
    OPPO("4", "OPPO"),
    XIAOMI("5", "小米");

    private final String code;
    private final String name;

    ManufacturerType(String code, String name)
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
     * @param code 厂商代码
     * @return 厂商名称
     */
    public static String getNameByCode(String code)
    {
        for (ManufacturerType type : ManufacturerType.values())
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
     * @param code 厂商代码
     * @return 厂商枚举
     */
    public static ManufacturerType getByCode(String code)
    {
        for (ManufacturerType type : ManufacturerType.values())
        {
            if (type.getCode().equals(code))
            {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有厂商映射（code -> name）
     * 
     * @return 厂商映射
     */
    public static Map<String, String> getAllManufacturers()
    {
        Map<String, String> map = new HashMap<>();
        for (ManufacturerType type : ManufacturerType.values())
        {
            map.put(type.getCode(), type.getName());
        }
        return map;
    }
}

