package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 处理后的配置
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@ApiModel(value = "ProcessedConfig", description = "处理后的配置")
public class ProcessedConfig implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 是否推广用户，1：推广，0：非推广 */
    @ApiModelProperty("是否推广用户，1：推广，0：非推广")
    private Integer userType;

    /** 广告位配置 */
    @ApiModelProperty("广告位配置")
    private SlotConfig slotConfig;

    public Integer getUserType()
    {
        return userType;
    }

    public void setUserType(Integer userType)
    {
        this.userType = userType;
    }

    public SlotConfig getSlotConfig()
    {
        return slotConfig;
    }

    public void setSlotConfig(SlotConfig slotConfig)
    {
        this.slotConfig = slotConfig;
    }
}

