package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 素材配置对象 material_config
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class MaterialConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 配置ID */
    @Excel(name = "配置ID", cellType = ColumnType.NUMERIC)
    private Integer configId;

    /** 包名类型（1:应用、9:其他等） */
    @Excel(name = "包名类型", readConverterExp = "1=应用,9=其他")
    private String packageType;

    /** 所属包名 */
    @Excel(name = "所属包名")
    private String packageName;

    /** 厂商（1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米） */
    @Excel(name = "厂商")
    private Integer manufacturer;

    /** 渠道 */
    @Excel(name = "渠道")
    private String channel;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setConfigId(Integer configId) 
    {
        this.configId = configId;
    }

    public Integer getConfigId() 
    {
        return configId;
    }

    public void setPackageType(String packageType) 
    {
        this.packageType = packageType;
    }

    public String getPackageType() 
    {
        return packageType;
    }

    public void setPackageName(String packageName) 
    {
        this.packageName = packageName;
    }

    public String getPackageName() 
    {
        return packageName;
    }

    public void setManufacturer(Integer manufacturer) 
    {
        this.manufacturer = manufacturer;
    }

    public Integer getManufacturer() 
    {
        return manufacturer;
    }

    public void setChannel(String channel) 
    {
        this.channel = channel;
    }

    public String getChannel() 
    {
        return channel;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("configId", getConfigId())
            .append("packageType", getPackageType())
            .append("packageName", getPackageName())
            .append("manufacturer", getManufacturer())
            .append("channel", getChannel())
            .append("status", getStatus())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

