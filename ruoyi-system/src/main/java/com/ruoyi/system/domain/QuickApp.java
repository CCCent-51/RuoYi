package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 快应用列表对象 sys_quick_app
 *
 * @author ruoyi
 * @date 2026-02-07
 */
public class QuickApp extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 应用id */
    private Long appId;

    /** 应用名称 */
    @Excel(name = "应用名称")
    private String appName;

    /** 应用包名 */
    @Excel(name = "应用包名")
    private String appBundle;

    /** 包名缩写 */
    @Excel(name = "包名缩写")
    private String appBundleShort;

    /** 创建时间(秒级时间戳) */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Integer createTimeUnix;

    /** 更新时间(秒级时间戳) */
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Integer updateTimeUnix;

    /** 删除标志（1有效 null删除） */
    private Integer valid;

    public void setAppId(Long appId)
    {
        this.appId = appId;
    }

    public Long getAppId()
    {
        return appId;
    }

    public void setAppName(String appName)
    {
        this.appName = appName;
    }

    public String getAppName()
    {
        return appName;
    }

    public void setAppBundle(String appBundle)
    {
        this.appBundle = appBundle;
    }

    public String getAppBundle()
    {
        return appBundle;
    }

    public void setAppBundleShort(String appBundleShort)
    {
        this.appBundleShort = appBundleShort;
    }

    public String getAppBundleShort()
    {
        return appBundleShort;
    }

    public void setCreateTimeUnix(Integer createTimeUnix)
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Integer getCreateTimeUnix()
    {
        return createTimeUnix;
    }

    public void setUpdateTimeUnix(Integer updateTimeUnix)
    {
        this.updateTimeUnix = updateTimeUnix;
    }

    public Integer getUpdateTimeUnix()
    {
        return updateTimeUnix;
    }

    public void setValid(Integer valid)
    {
        this.valid = valid;
    }

    public Integer getValid()
    {
        return valid;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("appId", getAppId())
            .append("appName", getAppName())
            .append("appBundle", getAppBundle())
            .append("appBundleShort", getAppBundleShort())
            .append("createTimeUnix", getCreateTimeUnix())
            .append("updateTimeUnix", getUpdateTimeUnix())
            .append("valid", getValid())
            .toString();
    }
}

