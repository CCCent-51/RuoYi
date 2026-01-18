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

    /** 广告位ID */
    @Excel(name = "广告位ID", cellType = ColumnType.NUMERIC)
    private Long adSlotId;

    /** 联盟广告位ID */
    @Excel(name = "联盟广告位ID")
    private String adnSlotId;

    /** 广告位名称 */
    @Excel(name = "广告位名称")
    private String slotName;

    /** 广告类型（B:Banner，N:信息流广告，S:开屏广告，R:激励视频广告，I:插屏广告，M:互推盒子广告） */
    @Excel(name = "广告类型", readConverterExp = "B=Banner,N=信息流广告,S=开屏广告,R=激励视频广告,I=插屏广告,M=互推盒子广告")
    private String adType;

    /** 价格模式（M=托管(底价), B=bidding） */
    @Excel(name = "价格模式", readConverterExp = "M=托管(底价),B=bidding")
    private String priceMode;

    /** 广告位底价（元，保留2位小数） */
    @Excel(name = "广告位底价(元)", scale = 2, cellType = ColumnType.NUMERIC)
    private BigDecimal floorPrice;

    /** 状态（0启用 1未启用） */
    @Excel(name = "状态", readConverterExp = "0=启用,1=未启用")
    private String status;

    /** 是否有效（1有效 null删除） */
    private Integer valid;
    
    /** 用于查询的广告位ID列表（英文逗号分隔） */
    private String adSlotIds;

    public void setAdSlotId(Long adSlotId)
    {
        this.adSlotId = adSlotId;
    }

    public Long getAdSlotId()
    {
        return adSlotId;
    }

    public void setAdnSlotId(String adnSlotId)
    {
        this.adnSlotId = adnSlotId;
    }

    public String getAdnSlotId()
    {
        return adnSlotId;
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

    public void setValid(Integer valid)
    {
        this.valid = valid;
    }

    public Integer getValid()
    {
        return valid;
    }

    public void setAdSlotIds(String adSlotIds)
    {
        this.adSlotIds = adSlotIds;
    }

    public String getAdSlotIds()
    {
        return adSlotIds;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("adSlotId", getAdSlotId())
            .append("adnSlotId", getAdnSlotId())
            .append("slotName", getSlotName())
            .append("adType", getAdType())
            .append("priceMode", getPriceMode())
            .append("floorPrice", getFloorPrice())
            .append("status", getStatus())
            .append("valid", getValid())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

