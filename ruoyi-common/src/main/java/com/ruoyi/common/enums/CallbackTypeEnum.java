package com.ruoyi.common.enums;

/**
 * 回传方式枚举
 */
public enum CallbackTypeEnum
{
    AUTO(1, "自动回传"),
    MANUAL(2, "手动回传");

    private final Integer code;

    private final String desc;

    CallbackTypeEnum(Integer code, String desc)
    {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getDesc()
    {
        return desc;
    }

    public static String getDescByCode(Integer code)
    {
        if (code == null)
        {
            return null;
        }
        for (CallbackTypeEnum e : values())
        {
            if (e.code.equals(code))
            {
                return e.desc;
            }
        }
        return null;
    }
}

