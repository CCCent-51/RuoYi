package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 广告层级对象 ad_level
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class AdLevel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 配置ID（关联ad_order_config.id） */
    @Excel(name = "配置ID", cellType = ColumnType.NUMERIC)
    private Long configId;

    /** 厂商（1:荣耀，2:VIVO，3:华为，4:OPPO，5:小米） */
    @Excel(name = "厂商", readConverterExp = "1=荣耀,2=VIVO,3=华为,4=OPPO,5=小米")
    private String manufacturer;

    /** 代码位类型（N:原生，后续可扩展） */
    @Excel(name = "代码位类型", readConverterExp = "N=原生")
    private String slotType;

    /** 代码位价格（保留两位小数） */
    @Excel(name = "代码位价格", cellType = ColumnType.NUMERIC, scale = 2)
    private BigDecimal slotPrice;

    /** 代码位层级（同一配置下不能重复） */
    @Excel(name = "代码位层级", cellType = ColumnType.NUMERIC)
    private Integer levelOrder;

    /** 代码位ID列表（英文逗号分隔，如：1001,1002,1003） */
    @Excel(name = "代码位ID列表")
    private String slotIds;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setConfigId(Long configId) 
    {
        this.configId = configId;
    }

    public Long getConfigId() 
    {
        return configId;
    }

    public void setManufacturer(String manufacturer) 
    {
        this.manufacturer = manufacturer;
    }

    public String getManufacturer() 
    {
        return manufacturer;
    }

    public void setSlotType(String slotType) 
    {
        this.slotType = slotType;
    }

    public String getSlotType() 
    {
        return slotType;
    }

    public void setSlotPrice(BigDecimal slotPrice) 
    {
        this.slotPrice = slotPrice;
    }

    public BigDecimal getSlotPrice() 
    {
        return slotPrice;
    }

    public void setLevelOrder(Integer levelOrder) 
    {
        this.levelOrder = levelOrder;
    }

    public Integer getLevelOrder() 
    {
        return levelOrder;
    }

    public void setSlotIds(String slotIds) 
    {
        this.slotIds = slotIds;
    }

    public String getSlotIds() 
    {
        return slotIds;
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
            .append("id", getId())
            .append("configId", getConfigId())
            .append("manufacturer", getManufacturer())
            .append("slotType", getSlotType())
            .append("slotPrice", getSlotPrice())
            .append("levelOrder", getLevelOrder())
            .append("slotIds", getSlotIds())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

