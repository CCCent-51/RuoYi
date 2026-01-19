package com.ruoyi.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 事件类型枚举
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public enum EventType
{
    START_LAUNCH(1000, "开始启动"),
    LAUNCH_SUCCESS(1010, "启动成功"),
    AD_REQUEST(1020, "广告请求"),
    AD_FILL_SUCCESS(1030, "广告填充成功"),
    AD_EXPOSURE(1040, "广告展示"),
    AD_CLICK(1050, "广告点击"),
    AD_FILL_FAILED(1060, "广告填充失败"),
    MONETIZATION_POPUP_EXPOSURE(1070, "变现页弹窗页面曝光"),
    MONETIZATION_POPUP_CLICK(1080, "变现页弹窗页面点击");

    private final Integer code;
    private final String name;

    EventType(Integer code, String name)
    {
        this.code = code;
        this.name = name;
    }

    public Integer getCode()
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
     * @param code 事件类型代码
     * @return 事件类型名称
     */
    public static String getNameByCode(Integer code)
    {
        for (EventType type : EventType.values())
        {
            if (type.getCode().equals(code))
            {
                return type.getName();
            }
        }
        return String.valueOf(code);
    }

    /**
     * 根据code获取枚举
     *
     * @param code 事件类型代码
     * @return 事件类型枚举
     */
    public static EventType getByCode(Integer code)
    {
        for (EventType type : EventType.values())
        {
            if (type.getCode().equals(code))
            {
                return type;
            }
        }
        return null;
    }

    /**
     * 获取所有事件类型映射（code -> name）
     *
     * @return 事件类型映射
     */
    public static Map<Integer, String> getAllEventTypes()
    {
        Map<Integer, String> map = new HashMap<>();
        for (EventType type : EventType.values())
        {
            map.put(type.getCode(), type.getName());
        }
        return map;
    }

    /**
     * 是否为广告展示事件
     *
     * @param code 事件类型代码
     * @return 是否为广告展示事件
     */
    public static boolean isAdExposure(Integer code)
    {
        return AD_EXPOSURE.getCode().equals(code);
    }

    /**
     * 是否为广告点击事件
     *
     * @param code 事件类型代码
     * @return 是否为广告点击事件
     */
    public static boolean isAdClick(Integer code)
    {
        return AD_CLICK.getCode().equals(code);
    }
}
