package com.ruoyi.common.enums;

/**
 * 广告匹配策略-匹配符枚举
 *
 * code: 与前端/数据库交互的枚举值
 * info: 前端展示中文
 */
public enum AdMatchStrategyMatchTypeEnum
{
    IN("in", "是其中一个");

    private final String code;
    private final String info;

    AdMatchStrategyMatchTypeEnum(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }

    public static boolean isValid(String code)
    {
        if (code == null)
        {
            return false;
        }
        for (AdMatchStrategyMatchTypeEnum item : values())
        {
            if (item.getCode().equals(code))
            {
                return true;
            }
        }
        return false;
    }

    public static String getInfoByCode(String code)
    {
        if (code == null)
        {
            return null;
        }
        for (AdMatchStrategyMatchTypeEnum item : values())
        {
            if (item.getCode().equals(code))
            {
                return item.getInfo();
            }
        }
        return code;
    }
}
