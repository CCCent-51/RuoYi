package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 广告位匹配策略对象 ad_strategy_config
 * 
 * @author ruoyi
 * @date 2026-02-11
 */
public class AdMatchStrategyConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 策略ID */
    private Long strategyId;

    /** 快应用ID */
    @Excel(name = "快应用ID")
    private Long appId;

    /** 广告顺序配置id */
    @Excel(name = "广告顺序配置id")
    private Long configId;

    /** 匹配条件列表(Json格式) */
    @Excel(name = "匹配条件列表(Json格式)")
    private String matchCondition;

    /** 序号,表示顺序 */
    @Excel(name = "序号,表示顺序")
    private Integer sequence;

    /** 逻辑删除标识(1有效, null删除) */
    private Integer valid;

    /** 创建时间(秒级Unix时间戳) */
    private Long createTimeUnix;

    /** 更新时间(秒级Unix时间戳) */
    private Long updateTimeUnix;

    public void setStrategyId(Long strategyId) 
    {
        this.strategyId = strategyId;
    }

    public Long getStrategyId() 
    {
        return strategyId;
    }

    public void setAppId(Long appId) 
    {
        this.appId = appId;
    }

    public Long getAppId() 
    {
        return appId;
    }

    public void setConfigId(Long configId) 
    {
        this.configId = configId;
    }

    public Long getConfigId() 
    {
        return configId;
    }

    public void setMatchCondition(String matchCondition) 
    {
        this.matchCondition = matchCondition;
    }

    public String getMatchCondition() 
    {
        return matchCondition;
    }

    public void setSequence(Integer sequence) 
    {
        this.sequence = sequence;
    }

    public Integer getSequence() 
    {
        return sequence;
    }

    public void setValid(Integer valid) 
    {
        this.valid = valid;
    }

    public Integer getValid() 
    {
        return valid;
    }

    public void setCreateTimeUnix(Long createTimeUnix) 
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Long getCreateTimeUnix() 
    {
        return createTimeUnix;
    }

    public void setUpdateTimeUnix(Long updateTimeUnix) 
    {
        this.updateTimeUnix = updateTimeUnix;
    }

    public Long getUpdateTimeUnix() 
    {
        return updateTimeUnix;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("strategyId", getStrategyId())
            .append("appId", getAppId())
            .append("configId", getConfigId())
            .append("matchCondition", getMatchCondition())
            .append("sequence", getSequence())
            .append("valid", getValid())
            .append("createTimeUnix", getCreateTimeUnix())
            .append("updateTimeUnix", getUpdateTimeUnix())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .toString();
    }
}
