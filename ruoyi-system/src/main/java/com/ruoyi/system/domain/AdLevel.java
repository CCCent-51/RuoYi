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

    /** 快应用ID */
    @Excel(name = "快应用ID", cellType = ColumnType.NUMERIC)
    private Long appId;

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

    /** 广告位ID列表（英文逗号分隔，绑定ad_slot表的ad_slot_id） */
    @Excel(name = "广告位ID列表")
    private String adSlotIds;

    /** 是否有效（1有效 null删除） */
    private Integer valid;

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

    public void setAdSlotIds(String adSlotIds)
    {
        this.adSlotIds = adSlotIds;
    }

    public String getAdSlotIds()
    {
        return adSlotIds;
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
            .append("id", getId())
            .append("appId", getAppId())
            .append("configId", getConfigId())
            .append("manufacturer", getManufacturer())
            .append("slotType", getSlotType())
            .append("slotPrice", getSlotPrice())
            .append("levelOrder", getLevelOrder())
            .append("adSlotIds", getAdSlotIds())
            .append("valid", getValid())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

