package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import java.util.List;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 原生广告配置
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@ApiModel(value = "NativeSlotConfig", description = "原生广告配置")
public class NativeSlotConfig implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 广告位配置顺序列表（已排好序） */
    @ApiModelProperty("广告位配置顺序列表（已排好序）")
    private List<AdSlotOrderVO> slotOrderList;

    public List<AdSlotOrderVO> getSlotOrderList()
    {
        return slotOrderList;
    }

    public void setSlotOrderList(List<AdSlotOrderVO> slotOrderList)
    {
        this.slotOrderList = slotOrderList;
    }
}

