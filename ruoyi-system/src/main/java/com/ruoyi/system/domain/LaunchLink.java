package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 投放链接对象 launch_link
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
public class LaunchLink extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private Long id;

    /** 链接ID */
    @Excel(name = "链接ID")
    private String linkId;

    /** 链接地址 */
    @Excel(name = "链接")
    private String detectionUrl;

    /** hap链接（可选） */
    @Excel(name = "hap链接")
    private String hapUrl;

    /** 链接配置ID */
    @Excel(name = "链接配置ID")
    private Long linkConfigId;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 删除标志 */
    private String delFlag;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setLinkId(String linkId)
    {
        this.linkId = linkId;
    }

    public String getLinkId()
    {
        return linkId;
    }

    public void setDetectionUrl(String detectionUrl)
    {
        this.detectionUrl = detectionUrl;
    }

    public String getDetectionUrl()
    {
        return detectionUrl;
    }

    public void setHapUrl(String hapUrl)
    {
        this.hapUrl = hapUrl;
    }

    public String getHapUrl()
    {
        return hapUrl;
    }

    public void setLinkConfigId(Long linkConfigId)
    {
        this.linkConfigId = linkConfigId;
    }

    public Long getLinkConfigId()
    {
        return linkConfigId;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    /** 创建时间（秒级时间戳） */
    private Long createTimeUnix;

    /** 更新时间（秒级时间戳） */
    private Long updateTimeUnix;

    public Long getCreateTimeUnix()
    {
        return createTimeUnix;
    }

    public void setCreateTimeUnix(Long createTimeUnix)
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Long getUpdateTimeUnix()
    {
        return updateTimeUnix;
    }

    public void setUpdateTimeUnix(Long updateTimeUnix)
    {
        this.updateTimeUnix = updateTimeUnix;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("linkId", getLinkId())
            .append("detectionUrl", getDetectionUrl())
            .append("hapUrl", getHapUrl())
            .append("linkConfigId", getLinkConfigId())
            .append("remark", getRemark())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("createTimeUnix", getCreateTimeUnix())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("updateTimeUnix", getUpdateTimeUnix())
            .toString();
    }
}


