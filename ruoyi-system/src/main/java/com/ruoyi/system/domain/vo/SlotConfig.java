package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 广告位配置
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@ApiModel(value = "SlotConfig", description = "广告位配置")
public class SlotConfig implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 原生广告配置 */
    @ApiModelProperty("原生广告配置")
    @JSONField(name = "native")
    private NativeSlotConfig nativeConfig;

    public NativeSlotConfig getNative()
    {
        return nativeConfig;
    }

    public void setNative(NativeSlotConfig nativeConfig)
    {
        this.nativeConfig = nativeConfig;
    }
}

