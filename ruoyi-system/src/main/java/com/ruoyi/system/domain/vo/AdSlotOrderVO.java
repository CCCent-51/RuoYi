package com.ruoyi.system.domain.vo;

import java.io.Serializable;

/**
 * C端广告位顺序返回实体
 *
 * 说明：
 *  - 已按业务规则排好顺序
 *  - 单条数据对应一个广告位的一次展示机会
 *
 * 字段含义：
 *  - slotId  ：广告位ID（ad_slot 表的 adn_slot_id 字段）
 *  - showType：广告渲染类型，码值由 AdShowTypeEnum 维护（0：三屏，1：全屏）
 *  - priceMode：价格模式（M=托管(底价),B=bidding），来自 ad_slot.price_mode
 *  - priceFen：底价（单位分），托管类型从 floor_price 转换，bidding 类型为 0
 *
 * @author ruoyi
 * @date 2025-01-30
 */
public class AdSlotOrderVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 广告位主键ID（ad_slot.ad_slot_id） */
    private Long id;

    /** 广告位ID（ad_slot.adn_slot_id） */
    private String slotId;

    /** 广告渲染类型：0三屏，1全屏 */
    private Integer showType;

    /** 价格模式：M=托管(底价),B=bidding */
    private String priceMode;

    /** 底价（单位分），托管类型有值，bidding 类型为0 */
    private Long priceFen;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getSlotId()
    {
        return slotId;
    }

    public void setSlotId(String slotId)
    {
        this.slotId = slotId;
    }

    public Integer getShowType()
    {
        return showType;
    }

    public void setShowType(Integer showType)
    {
        this.showType = showType;
    }

    public String getPriceMode()
    {
        return priceMode;
    }

    public void setPriceMode(String priceMode)
    {
        this.priceMode = priceMode;
    }

    public Long getPriceFen()
    {
        return priceFen;
    }

    public void setPriceFen(Long priceFen)
    {
        this.priceFen = priceFen;
    }
}


