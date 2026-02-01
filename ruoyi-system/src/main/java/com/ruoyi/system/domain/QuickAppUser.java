package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 快应用用户表对象 quick_app_user
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public class QuickAppUser extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 设备id：对应埋点表的deviceID */
    @Excel(name = "设备id")
    private String deviceId;

    /** 来源宿主包名：对应埋点表的sourceBundle，该字段作用是如果配置链接配置中配置了过滤包，则这种用户不回传，但计算预估收益不考虑过滤 */
    @Excel(name = "来源宿主包名")
    private String sourceBundle;

    /** 推广渠道ID：对应埋点表的UAchannelID */
    @Excel(name = "推广渠道ID")
    private String uaChannelId;

    /** 推广账号ID：对应埋点表的UAaccountID */
    @Excel(name = "推广账号ID")
    private String uaAccountId;

    /** 推广计划ID：对应埋点表的UAplanID */
    @Excel(name = "推广计划ID")
    private String uaPlanId;

    /** 推广广告组ID：对应埋点表的UAgroupID */
    @Excel(name = "推广广告组ID")
    private String uaGroupId;

    /** 推广创意ID：对应埋点表的UAcreativeID */
    @Excel(name = "推广创意ID")
    private String uaCreativeId;

    /** 投放侧trackId：三方监测接口里的__TRACK_ID__值，字符串类型，最大长度4096字节 */
    @Excel(name = "投放侧trackId")
    private String uaTrackId;

    /** 广告主id：三方监测接口里的__ADVERTISER_ID__值，字符串类型，最大长度255个字符 */
    @Excel(name = "广告主id")
    private String uaAdvertiserId;

    /** 推广链接ID：对应埋点表的UAlinkID */
    @Excel(name = "推广链接ID")
    private String uaLinkId;

    /** 推广媒体位ID：对应埋点表的UAsiteID */
    @Excel(name = "推广媒体位ID")
    private String uaSiteId;

    /** 推广落地页ID：对应埋点表的UAlandingID */
    @Excel(name = "推广落地页ID")
    private String uaLandingId;

    /** 启动成功时间：秒级时间戳，整数类型，本记录是在埋点事件为启动成功时初始化，因此该字段的值是对应启动成功事件的创建时间 */
    @Excel(name = "启动成功时间")
    private Integer launchSuccessTime;

    /** 曝光量：count（埋点表的曝光事件/广告展示事件），整数类型 */
    @Excel(name = "曝光量")
    private Integer exposureCount;

    /** 点击量：count（埋点表的点击事件），整数类型 */
    @Excel(name = "点击量")
    private Integer clickCount;

    /** 以"分"为单位的最高ecpm，即单位：分/cpm，值为埋点表点击事件的max（ecpmFen），整数类型 */
    @Excel(name = "以\"分\"为单位的最高ecpm")
    private Integer maxEcpmFen;

    /** 以"分"为单位的平均ecpm，值为埋点表曝光事件的sum（ecpmFen）/count，整数类型 */
    @Excel(name = "以\"分\"为单位的平均ecpm")
    private Integer avgEcpmFen;

    /** 以"分"为单位的arpu值，值为埋点表曝光事件(即广告展示事件)的sum（ecpmFen）/1000 （备注：除以1000转化为单个请求），整数类型 */
    @Excel(name = "以\"分\"为单位的arpu值")
    private Integer arpuFen;

    /** 指标是否计算完成：N表示未计算完成，Y表示计算完成，默认值为N，字符串类型 */
    @Excel(name = "指标是否计算完成")
    private String calcCompleted;

    /** 是否已回传：N表示未回传，Y表示已回传，默认值为N，字符串类型 */
    @Excel(name = "是否已回传")
    private String callbacked;

    /** 回传时间：秒级时间戳，默认值为null */
    @Excel(name = "回传时间")
    private Integer callbackTime;

    /** 回传方式：1-自动回传，2-手动回传，null-尚未回传 */
    @Excel(name = "回传方式")
    private Integer callbackType;

    /** 用户表索引字段：由ua_link_id、ua_group_id、calc_completed、callbacked 4个字段的值中间下划线组成的字符串，字段为null则用-1代替 */
    @Excel(name = "用户表索引字段")
    private String userKey;

    /** 用户分层字段：数字类型，默认值是-1，有值的话一般会在1~5之间，最大不超过10 */
    @Excel(name = "用户分层字段")
    private Integer userLevel;

    /** 指标计算完成的时间：秒级时间戳，默认值为null */
    @Excel(name = "指标计算完成的时间")
    private Integer calcFinishTime;

    /** 创建时间戳，秒级Unix时间戳 */
    @Excel(name = "创建时间戳")
    private Integer createTimeUnix;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setDeviceId(String deviceId)
    {
        this.deviceId = deviceId;
    }

    public String getDeviceId()
    {
        return deviceId;
    }

    public void setSourceBundle(String sourceBundle)
    {
        this.sourceBundle = sourceBundle;
    }

    public String getSourceBundle()
    {
        return sourceBundle;
    }

    public void setUaChannelId(String uaChannelId)
    {
        this.uaChannelId = uaChannelId;
    }

    public String getUaChannelId()
    {
        return uaChannelId;
    }

    public void setUaAccountId(String uaAccountId)
    {
        this.uaAccountId = uaAccountId;
    }

    public String getUaAccountId()
    {
        return uaAccountId;
    }

    public void setUaPlanId(String uaPlanId)
    {
        this.uaPlanId = uaPlanId;
    }

    public String getUaPlanId()
    {
        return uaPlanId;
    }

    public void setUaGroupId(String uaGroupId)
    {
        this.uaGroupId = uaGroupId;
    }

    public String getUaGroupId()
    {
        return uaGroupId;
    }

    public void setUaCreativeId(String uaCreativeId)
    {
        this.uaCreativeId = uaCreativeId;
    }

    public String getUaCreativeId()
    {
        return uaCreativeId;
    }

    public void setUaTrackId(String uaTrackId)
    {
        this.uaTrackId = uaTrackId;
    }

    public String getUaTrackId()
    {
        return uaTrackId;
    }

    public void setUaAdvertiserId(String uaAdvertiserId)
    {
        this.uaAdvertiserId = uaAdvertiserId;
    }

    public String getUaAdvertiserId()
    {
        return uaAdvertiserId;
    }

    public void setUaLinkId(String uaLinkId)
    {
        this.uaLinkId = uaLinkId;
    }

    public String getUaLinkId()
    {
        return uaLinkId;
    }

    public void setUaSiteId(String uaSiteId)
    {
        this.uaSiteId = uaSiteId;
    }

    public String getUaSiteId()
    {
        return uaSiteId;
    }

    public void setUaLandingId(String uaLandingId)
    {
        this.uaLandingId = uaLandingId;
    }

    public String getUaLandingId()
    {
        return uaLandingId;
    }

    public void setLaunchSuccessTime(Integer launchSuccessTime)
    {
        this.launchSuccessTime = launchSuccessTime;
    }

    public Integer getLaunchSuccessTime()
    {
        return launchSuccessTime;
    }

    public void setExposureCount(Integer exposureCount)
    {
        this.exposureCount = exposureCount;
    }

    public Integer getExposureCount()
    {
        return exposureCount;
    }

    public void setClickCount(Integer clickCount)
    {
        this.clickCount = clickCount;
    }

    public Integer getClickCount()
    {
        return clickCount;
    }

    public void setMaxEcpmFen(Integer maxEcpmFen)
    {
        this.maxEcpmFen = maxEcpmFen;
    }

    public Integer getMaxEcpmFen()
    {
        return maxEcpmFen;
    }

    public void setAvgEcpmFen(Integer avgEcpmFen)
    {
        this.avgEcpmFen = avgEcpmFen;
    }

    public Integer getAvgEcpmFen()
    {
        return avgEcpmFen;
    }

    public void setArpuFen(Integer arpuFen)
    {
        this.arpuFen = arpuFen;
    }

    public Integer getArpuFen()
    {
        return arpuFen;
    }

    public void setCalcCompleted(String calcCompleted)
    {
        this.calcCompleted = calcCompleted;
    }

    public String getCalcCompleted()
    {
        return calcCompleted;
    }

    public void setCallbacked(String callbacked)
    {
        this.callbacked = callbacked;
    }

    public String getCallbacked()
    {
        return callbacked;
    }

    public void setCallbackTime(Integer callbackTime)
    {
        this.callbackTime = callbackTime;
    }

    public Integer getCallbackTime()
    {
        return callbackTime;
    }

    public void setCallbackType(Integer callbackType)
    {
        this.callbackType = callbackType;
    }

    public Integer getCallbackType()
    {
        return callbackType;
    }

    public void setUserKey(String userKey)
    {
        this.userKey = userKey;
    }

    public String getUserKey()
    {
        return userKey;
    }

    public void setUserLevel(Integer userLevel)
    {
        this.userLevel = userLevel;
    }

    public Integer getUserLevel()
    {
        return userLevel;
    }

    public void setCalcFinishTime(Integer calcFinishTime)
    {
        this.calcFinishTime = calcFinishTime;
    }

    public Integer getCalcFinishTime()
    {
        return calcFinishTime;
    }

    public void setCreateTimeUnix(Integer createTimeUnix)
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Integer getCreateTimeUnix()
    {
        return createTimeUnix;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("deviceId", getDeviceId())
            .append("sourceBundle", getSourceBundle())
            .append("uaChannelId", getUaChannelId())
            .append("uaAccountId", getUaAccountId())
            .append("uaPlanId", getUaPlanId())
            .append("uaGroupId", getUaGroupId())
            .append("uaCreativeId", getUaCreativeId())
            .append("uaTrackId", getUaTrackId())
            .append("uaAdvertiserId", getUaAdvertiserId())
            .append("uaLinkId", getUaLinkId())
            .append("uaSiteId", getUaSiteId())
            .append("uaLandingId", getUaLandingId())
            .append("launchSuccessTime", getLaunchSuccessTime())
            .append("exposureCount", getExposureCount())
            .append("clickCount", getClickCount())
            .append("maxEcpmFen", getMaxEcpmFen())
            .append("avgEcpmFen", getAvgEcpmFen())
            .append("arpuFen", getArpuFen())
            .append("calcCompleted", getCalcCompleted())
            .append("callbacked", getCallbacked())
            .append("callbackTime", getCallbackTime())
            .append("callbackType", getCallbackType())
            .append("createTimeUnix", getCreateTimeUnix())
            .toString();
    }
}
