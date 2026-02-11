package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 广告顺序配置对象 ad_order_config
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class AdOrderConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 快应用ID */
    @Excel(name = "快应用ID")
    private Long appId;

    /** 配置名称 */
    @Excel(name = "配置名称")
    private String configName;

    /** 是否有效（1有效 null删除） */
    private Integer valid;

    /** 搜索关键字（模糊匹配名称或精确ID） */
    private String keyword;

    /** 搜索关键字ID（keyword为纯数字时使用） */
    private Long keywordId;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setAppId(Long appId) 
    {
        this.appId = appId;
    }

    public Long getAppId() 
    {
        return appId;
    }

    public void setConfigName(String configName) 
    {
        this.configName = configName;
    }

    public String getConfigName() 
    {
        return configName;
    }

    public void setValid(Integer valid)
    {
        this.valid = valid;
    }

    public Integer getValid()
    {
        return valid;
    }

    public void setKeyword(String keyword)
    {
        this.keyword = keyword;
    }

    public String getKeyword()
    {
        return keyword;
    }

    public void setKeywordId(Long keywordId)
    {
        this.keywordId = keywordId;
    }

    public Long getKeywordId()
    {
        return keywordId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("appId", getAppId())
            .append("configName", getConfigName())
            .append("valid", getValid())
            .append("keyword", getKeyword())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

