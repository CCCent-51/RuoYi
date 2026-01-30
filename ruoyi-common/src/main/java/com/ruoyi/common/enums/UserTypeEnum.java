package com.ruoyi.common.enums;

/**
 * 用户类型枚举
 * 
 * 说明：
 *  - code 为对外/存储使用的码值
 *  - desc 为中文描述
 * 
 * 当前业务约定：
 *  - 0：非推广
 *  - 1：推广
 * 
 * @author ruoyi
 * @date 2025-01-30
 */
public enum UserTypeEnum
{
    /** 非推广 */
    NON_PROMOTION(0, "非推广"),

    /** 推广 */
    PROMOTION(1, "推广");

    private final Integer code;

    private final String desc;

    UserTypeEnum(Integer code, String desc)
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

    /**
     * 根据码值获取枚举
     *
     * @param code 码值
     * @return 枚举值，未匹配到返回 null
     */
    public static UserTypeEnum fromCode(Integer code)
    {
        if (code == null)
        {
            return null;
        }
        for (UserTypeEnum e : values())
        {
            if (e.code.equals(code))
            {
                return e;
            }
        }
        return null;
    }
}

