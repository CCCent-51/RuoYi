package com.ruoyi.common.enums;

/**
 * 广告渲染类型枚举
 *
 * 说明：
 *  - code 为对外/存储使用的码值
 *  - desc 为中文描述
 *
 * 当前业务约定：
 *  - 0：三屏
 *  - 1：全屏
 *
 * 后续如需扩展新的渲染类型，可在此枚举中新增。
 *
 * @author ruoyi
 * @date 2025-01-30
 */
public enum AdShowTypeEnum
{
    /** 三屏展示 */
    THREE_SCREEN(0, "三屏"),

    /** 全屏展示 */
    FULL_SCREEN(1, "全屏");

    private final int code;

    private final String desc;

    AdShowTypeEnum(int code, String desc)
    {
        this.code = code;
        this.desc = desc;
    }

    public int getCode()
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
    public static AdShowTypeEnum fromCode(Integer code)
    {
        if (code == null)
        {
            return null;
        }
        for (AdShowTypeEnum e : values())
        {
            if (e.code == code.intValue())
            {
                return e;
            }
        }
        return null;
    }

    /**
     * 随机返回一个渲染类型（当前为 50/50）
     */
    public static AdShowTypeEnum random()
    {
        // 简单 50/50 随机，后续如需权重可在此调整
        return Math.random() < 0.5 ? THREE_SCREEN : FULL_SCREEN;
    }
}


