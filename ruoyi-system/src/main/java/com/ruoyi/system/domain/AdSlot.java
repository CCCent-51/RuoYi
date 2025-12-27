package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

/**
 * 广告位对象 ad_slot
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class AdSlot extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 广告位ID（业务标识，唯一键） */
    @Excel(name = "广告位ID", cellType = ColumnType.NUMERIC)
    private Long slotId;

    /** 广告位名称 */
    @Excel(name = "广告位名称")
    private String slotName;

    /** 广告类型（B:Banner，N:信息流广告，S:开屏广告，R:激励视频广告，I:插屏广告，M:互推盒子广告） */
    @Excel(name = "广告类型", readConverterExp = "B=Banner,N=信息流广告,S=开屏广告,R=激励视频广告,I=插屏广告,M=互推盒子广告")
    private String adType;

    /** 价格模式（M=托管(低价), B=bidding） */
    @Excel(name = "价格模式", readConverterExp = "M=托管(低价),B=bidding")
    private String priceMode;

    /** 广告位低价（元，保留2位小数） */
    @Excel(name = "广告位低价(元)", scale = 2, cellType = ColumnType.NUMERIC)
    private BigDecimal floorPrice;

    /** 状态（0启用 1未启用） */
    @Excel(name = "状态", readConverterExp = "0=启用,1=未启用")
    private String status;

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

    public void setSlotId(Long slotId) 
    {
        this.slotId = slotId;
    }

    public Long getSlotId() 
    {
        return slotId;
    }

    public void setSlotName(String slotName) 
    {
        this.slotName = slotName;
    }

    public String getSlotName() 
    {
        return slotName;
    }

    public void setAdType(String adType) 
    {
        this.adType = adType;
    }

    public String getAdType() 
    {
        return adType;
    }

    public void setPriceMode(String priceMode)
    {
        this.priceMode = priceMode;
    }

    public String getPriceMode()
    {
        return priceMode;
    }

    public void setFloorPrice(BigDecimal floorPrice)
    {
        this.floorPrice = floorPrice;
    }

    public BigDecimal getFloorPrice()
    {
        return floorPrice;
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
            .append("id", getId())
            .append("slotId", getSlotId())
            .append("slotName", getSlotName())
            .append("adType", getAdType())
            .append("priceMode", getPriceMode())
            .append("floorPrice", getFloorPrice())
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

