package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 价格模式枚举
 * 
 * M = 托管(底价)
 * B = bidding
 * 
 * @author ruoyi
 * @date 2025-12-27
 */
public enum PriceMode
{
    MANAGED("M", "托管(底价)"),
    BIDDING("B", "bidding");

    private final String code;
    private final String name;

    PriceMode(String code, String name)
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

    public static String getNameByCode(String code)
    {
        for (PriceMode p : PriceMode.values())
        {
            if (p.getCode().equals(code))
            {
                return p.getName();
            }
        }
        return code;
    }

    public static PriceMode getByCode(String code)
    {
        for (PriceMode p : PriceMode.values())
        {
            if (p.getCode().equals(code))
            {
                return p;
            }
        }
        return null;
    }

    public static Map<String, String> getAllModes()
    {
        Map<String, String> map = new HashMap<>();
        for (PriceMode p : PriceMode.values())
        {
            map.put(p.getCode(), p.getName());
        }
        return map;
    }
}


