package com.ruoyi.common.enums;

/**
 * 广告匹配策略-匹配字段名枚举
 *
 * code: 与前端/数据库交互的枚举值
 * info: 前端展示中文
 */
public enum AdMatchStrategyFieldNameEnum
{
    CHANNEL_ID("channel_id", "渠道ID"),
    APP_BUNDLE("app_bundle", "包名"),
    LINK_ID("link_id", "链接ID");

    private final String code;
    private final String info;

    AdMatchStrategyFieldNameEnum(String code, String info)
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
        for (AdMatchStrategyFieldNameEnum item : values())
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
        for (AdMatchStrategyFieldNameEnum item : values())
        {
            if (item.getCode().equals(code))
            {
                return item.getInfo();
            }
        }
        return code;
    }
}
