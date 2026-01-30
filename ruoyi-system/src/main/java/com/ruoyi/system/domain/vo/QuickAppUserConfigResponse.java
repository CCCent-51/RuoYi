package com.ruoyi.system.domain.vo;

import java.io.Serializable;
import com.alibaba.fastjson2.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 快应用用户配置接口返回值
 *
 * @author ruoyi
 * @date 2025-01-30
 */
@ApiModel(value = "QuickAppUserConfigResponse", description = "快应用用户配置接口返回值")
public class QuickAppUserConfigResponse implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 处理后的配置 */
    @ApiModelProperty("处理后的配置")
    private ProcessedConfig processedConfig;

    /** 静态配置（JSON对象） */
    @ApiModelProperty("静态配置（JSON对象）")
    private JSONObject staticConfig;

    public ProcessedConfig getProcessedConfig()
    {
        return processedConfig;
    }

    public void setProcessedConfig(ProcessedConfig processedConfig)
    {
        this.processedConfig = processedConfig;
    }

    public JSONObject getStaticConfig()
    {
        return staticConfig;
    }

    public void setStaticConfig(JSONObject staticConfig)
    {
        this.staticConfig = staticConfig;
    }
}

