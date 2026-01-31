package com.ruoyi.web.controller.open.dto;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 批量埋点入参包装类
 */
@ApiModel(value = "EventTrackingBatchRequest", description = "批量埋点入参包装类")
public class EventTrackingBatchRequest implements Serializable
{
    private static final long serialVersionUID = 9237937594757L;

    @ApiModelProperty(value = "埋点事件列表（最多10条）", required = true)
    private List<EventTrackingMetricDTO> metricList;

    /** 原始投放参数串，格式为 GET 参数串（不需要 URL 解码） */
    @ApiModelProperty(value = "原始投放参数串，格式为 GET 参数串（不需要 URL 解码）", required = false)
    private String originalDeliveryParams;

    public List<EventTrackingMetricDTO> getMetricList()
    {
        return metricList;
    }

    public void setMetricList(List<EventTrackingMetricDTO> metricList)
    {
        this.metricList = metricList;
    }

    public String getOriginalDeliveryParams()
    {
        return originalDeliveryParams;
    }

    public void setOriginalDeliveryParams(String originalDeliveryParams)
    {
        this.originalDeliveryParams = originalDeliveryParams;
    }
}

