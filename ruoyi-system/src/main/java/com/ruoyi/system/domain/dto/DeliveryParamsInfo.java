package com.ruoyi.system.domain.dto;

import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;

/**
 * originalDeliveryParams 解析结果对象
 */
public class DeliveryParamsInfo implements Serializable
{
    private static final long serialVersionUID = 1L;

    @JSONField(name = "oaid")
    private String oaid;
    @JSONField(name = "ip")
    private String userIp;
    @JSONField(name = "request_id")
    private String requestId;
    @JSONField(name = "channel_id")
    private String uaChannelId;
    @JSONField(name = "link_id")
    private String uaLinkId;
    private String uaLandingId;
    private String uaSiteId;
    private String uaAccountId;
    @JSONField(name = "campaign_id")
    private String uaPlanId;
    @JSONField(name = "group_id")
    private String uaGroupId;
    @JSONField(name = "creative_id")
    private String uaCreativeId;
    @JSONField(name = "track_id")
    private String uaTrackId;
    @JSONField(name = "advertiser_id")
    private String uaAdvertiserId;
    // 是否白名单用户，true表示白名单，null和false表示非白名单用户
    @JSONField(name = "is_w")
    private Boolean isW;
    

    public String getOaid()
    {
        return oaid;
    }

    public void setOaid(String oaid)
    {
        this.oaid = oaid;
    }

    public String getUserIp()
    {
        return userIp;
    }

    public void setUserIp(String userIp)
    {
        this.userIp = userIp;
    }

    public String getRequestId()
    {
        return requestId;
    }

    public void setRequestId(String requestId)
    {
        this.requestId = requestId;
    }

    public String getUaChannelId()
    {
        return uaChannelId;
    }

    public void setUaChannelId(String uaChannelId)
    {
        this.uaChannelId = uaChannelId;
    }

    public String getUaLinkId()
    {
        return uaLinkId;
    }

    public void setUaLinkId(String uaLinkId)
    {
        this.uaLinkId = uaLinkId;
    }

    public String getUaLandingId()
    {
        return uaLandingId;
    }

    public void setUaLandingId(String uaLandingId)
    {
        this.uaLandingId = uaLandingId;
    }

    public String getUaSiteId()
    {
        return uaSiteId;
    }

    public void setUaSiteId(String uaSiteId)
    {
        this.uaSiteId = uaSiteId;
    }

    public String getUaAccountId()
    {
        return uaAccountId;
    }

    public void setUaAccountId(String uaAccountId)
    {
        this.uaAccountId = uaAccountId;
    }

    public String getUaPlanId()
    {
        return uaPlanId;
    }

    public void setUaPlanId(String uaPlanId)
    {
        this.uaPlanId = uaPlanId;
    }

    public String getUaGroupId()
    {
        return uaGroupId;
    }

    public void setUaGroupId(String uaGroupId)
    {
        this.uaGroupId = uaGroupId;
    }

    public String getUaCreativeId()
    {
        return uaCreativeId;
    }

    public void setUaCreativeId(String uaCreativeId)
    {
        this.uaCreativeId = uaCreativeId;
    }

    public String getUaTrackId()
    {
        return uaTrackId;
    }

    public void setUaTrackId(String uaTrackId)
    {
        this.uaTrackId = uaTrackId;
    }

    public String getUaAdvertiserId()
    {
        return uaAdvertiserId;
    }

    public void setUaAdvertiserId(String uaAdvertiserId)
    {
        this.uaAdvertiserId = uaAdvertiserId;
    }

    // 生成isW的get和set方法

    public Boolean getIsW() {
        return isW;
    }

    public void setIsW(Boolean isW) {
        this.isW = isW;
    }
}

