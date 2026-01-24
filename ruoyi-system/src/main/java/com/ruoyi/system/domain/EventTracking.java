package com.ruoyi.system.domain;

 
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 埋点表对象 event_tracking
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public class EventTracking extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 快应用ID：后台的快应用ID，数字类型 */
    @Excel(name = "快应用ID")
    private Integer appId;

    /** 快应用包名：快应用的包名，字符串类型，只允许出现字母、数字、点。如：com.tm.account */
    @Excel(name = "快应用包名")
    private String appBundle;

    /** 快应用包的版本：快应用的版本号，字符串类型，如：1.0.0 */
    @Excel(name = "快应用包的版本")
    private String appVersion;

    /** 快应用联盟平台版本号：快应用联盟平台版本号，数字类型，如：1123 */
    @Excel(name = "快应用联盟平台版本号")
    private Integer qaPlatformVersion;

    /** 厂商引擎版本号：厂商引擎版本号，字符串，格式：上架厂商_厂商引擎版本号，如：honor_6102 */
    @Excel(name = "厂商引擎版本号")
    private String engineVersion;

    /** 对应厂商快应用引擎版本号：对应厂商快应用引擎版本号，字符串，格式：上架厂商_对应厂商快应用引擎版本号 */
    @Excel(name = "对应厂商快应用引擎版本号")
    private String engineSubVersion;

    /** 设备ID：设备ID，用来标识唯一用户，字符串类型，取值逻辑：优先用oaid，没有则使用uuid */
    @Excel(name = "设备ID")
    private String deviceId;

    /** oaid：oaid，字符串类型 */
    @Excel(name = "oaid")
    private String oaid;

    /** uuid：uuid，字符串类型 */
    @Excel(name = "uuid")
    private String uuid;

    /** 设备品牌：设备品牌，字符串类型，如：honor */
    @Excel(name = "设备品牌")
    private String deviceBrand;

    /** 设备型号：设备型号，字符串类型，如：ALI-AN00 */
    @Excel(name = "设备型号")
    private String deviceModel;

    /** 操作系统：操作系统，字符串类型，枚举：Android, iOS, Harmony, unknown */
    @Excel(name = "操作系统")
    private String osType;

    /** 系统版本：系统版本，字符串类型，当前快应用只涉及安卓端，因此直接记录安卓系统版本，如安卓10则直接记录10 */
    @Excel(name = "系统版本")
    private String osVersion;

    /** 网络状态：网络状态，数字类型，0-未知，1-wifi，2-2G，3-3G，4-4G，5-5G */
    @Excel(name = "网络状态")
    private Integer network;

    /** 用户原始IP：即IP地址，字符串类型，ipv4格式：114.114.114.114，ipv6格式：2001:da8:202:10::36 */
    @Excel(name = "用户原始IP")
    private String userIp;

    /** 城市ID：通过userIp解析出来的城市ID，数字类型，只解析一级城市 */
    @Excel(name = "城市ID")
    private Integer cityId;

    /** 国家：根据userIp解析出来的国家，数字类型 */
    @Excel(name = "国家")
    private Integer countryId;

    /** 是否满足推广人群：是否推广用户，数字类型，1：推广，0：非推广 */
    @Excel(name = "是否满足推广人群")
    private Integer userType;

    /** 请求ID：请求ID，字符串类型 */
    @Excel(name = "请求ID")
    private String requestId;

    /** 事件类型：事件类型，数字类型：1000-开始启动，1010-启动成功，1020-广告请求，1030-广告填充成功，1040-广告展示，1050-广告点击，1060-广告填充失败，1070-变现页弹窗页面曝光，1080-变现页弹窗页面点击 */
    @Excel(name = "事件类型")
    private Integer eventType;

    /** 事件时间戳：事件对应的时间戳，数字类型，毫秒为单位的时间戳 */
    @Excel(name = "事件时间戳")
    private Long eventTime;

    /** 广告位顺序配置ID：快应用请求的后台的广告位顺序配置ID，数字类型 */
    @Excel(name = "广告位顺序配置ID")
    private Integer adConfigId;

    /** 广告类型：快应用请求的广告类型，字符串类型，一个字母表示：B-Banner, N-信息流广告, S-开屏广告, R-激励视频广告, I-插屏广告, M-互推盒子广告 */
    @Excel(name = "广告类型")
    private String adType;

    /** 联盟ID：聚合SDK返回的广告所属的联盟ID，字符串类型 */
    @Excel(name = "联盟ID")
    private String adnId;

    /** 联盟应用ID：聚合SDK返回的广告所属的联盟应用ID，字符串类型 */
    @Excel(name = "联盟应用ID")
    private String adnAppId;

    /** 联盟广告位ID：聚合SDK返回的广告所属的联盟代码位ID，字符串类型 */
    @Excel(name = "联盟广告位ID")
    private String adnAdSlotId;

    /** 错误码：聚合SDK返回的流量填充失败的错误码，字符串类型 */
    @Excel(name = "错误码")
    private String errorCode;

    /** 详细信息：聚合SDK返回的流量填充失败的错误码对应的详细信息，字符串类型 */
    @Excel(name = "详细信息")
    private String msg;

    /** 以"分"为单位的ecpm，整数类型，bidding：取广告联盟返回的广告的mediaBid字段值，公式=mediaBid；非bidding：取云控下发的广告位ID的底价；以上单位均为 分/cpm */
    @Excel(name = "以\"分\"为单位的ecpm")
    private Integer ecpmFen;

    /** 广告转化类型：广告的转化类型，数字类型，枚举值自己定义，即：1-下载类，2-打开类，3-快应用类，9-其他 */
    @Excel(name = "广告转化类型")
    private Integer convertType;

    /** 是否通过按钮点击：聚合SDK回调的用户发生的点击事件是否发生在下载按钮上，数字类型：0-点击发生在非下载按钮区域，1-点击发生在下载按钮区域 */
    @Excel(name = "是否通过按钮点击")
    private Integer adButton;

    /** 广告主名称：荣耀联盟直接使用联盟返回的 brand 值，字符串类型，如抖音 */
    @Excel(name = "广告主名称")
    private String adBrand;

    /** 投放侧traceId：三方监测接口里的__TRACK_ID__值，字符串类型，最大长度4096字节 */
    @Excel(name = "投放侧traceId")
    private String uaTrackId;

    /** 广告主id：三方监测接口里的__ADVERTISER_ID__值，字符串类型，最大长度255个字符 */
    @Excel(name = "广告主id")
    private String uaAdvertiserId;

    /** 来源宿主包名：打开当前快应用的来源宿主App包名 */
    @Excel(name = "来源宿主包名")
    private String sourceBundle;

    /** 推广渠道ID：打开当前快应用的用户是通过哪个推广渠道ID买来的 */
    @Excel(name = "推广渠道ID")
    private String uaChannelId;

    /** 推广链接ID：打开当前快应用的用户是通过哪个推广链接ID买来的 */
    @Excel(name = "推广链接ID")
    private String uaLinkId;

    /** 推广落地页ID：打开当前快应用的用户是通过哪个推广落地页ID买来的 */
    @Excel(name = "推广落地页ID")
    private String uaLandingId;

    /** 推广媒体位ID：打开当前快应用的用户是通过哪个推广媒体位ID买来的 */
    @Excel(name = "推广媒体位ID")
    private String uaSiteId;

    /** 推广账号ID：打开当前快应用的用户是通过哪个推广账号ID买来的 */
    @Excel(name = "推广账号ID")
    private String uaAccountId;

    /** 推广计划ID：打开当前快应用的用户是通过哪个推广计划ID买来的 */
    @Excel(name = "推广计划ID")
    private String uaPlanId;

    /** 推广广告组ID：打开当前快应用的用户是通过哪个推广广告组ID买来的 */
    @Excel(name = "推广广告组ID")
    private String uaGroupId;

    /** 推广创意ID：打开当前快应用的用户是通过哪个推广创意ID买来的 */
    @Excel(name = "推广创意ID")
    private String uaCreativeId;

    /** 创建时间戳，毫秒级Unix时间戳（由接口传入） */
    @Excel(name = "创建时间戳(毫秒)")
    private Long createTimeMilliUnix;
    
    /** 写入DB的创建时间戳，毫秒级Unix时间戳（由服务写入） */
    @Excel(name = "写入DB时间戳(毫秒)")
    private Long dbCreateTimeMilliUnix;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setAppId(Integer appId)
    {
        this.appId = appId;
    }

    public Integer getAppId()
    {
        return appId;
    }

    public void setAppBundle(String appBundle)
    {
        this.appBundle = appBundle;
    }

    public String getAppBundle()
    {
        return appBundle;
    }

    public void setAppVersion(String appVersion)
    {
        this.appVersion = appVersion;
    }

    public String getAppVersion()
    {
        return appVersion;
    }

    public void setQaPlatformVersion(Integer qaPlatformVersion)
    {
        this.qaPlatformVersion = qaPlatformVersion;
    }

    public Integer getQaPlatformVersion()
    {
        return qaPlatformVersion;
    }

    public void setEngineVersion(String engineVersion)
    {
        this.engineVersion = engineVersion;
    }

    public String getEngineVersion()
    {
        return engineVersion;
    }

    public void setEngineSubVersion(String engineSubVersion)
    {
        this.engineSubVersion = engineSubVersion;
    }

    public String getEngineSubVersion()
    {
        return engineSubVersion;
    }

    public void setDeviceId(String deviceId)
    {
        this.deviceId = deviceId;
    }

    public String getDeviceId()
    {
        return deviceId;
    }

    public void setOaid(String oaid)
    {
        this.oaid = oaid;
    }

    public String getOaid()
    {
        return oaid;
    }

    public void setUuid(String uuid)
    {
        this.uuid = uuid;
    }

    public String getUuid()
    {
        return uuid;
    }

    public void setDeviceBrand(String deviceBrand)
    {
        this.deviceBrand = deviceBrand;
    }

    public String getDeviceBrand()
    {
        return deviceBrand;
    }

    public void setDeviceModel(String deviceModel)
    {
        this.deviceModel = deviceModel;
    }

    public String getDeviceModel()
    {
        return deviceModel;
    }

    public void setOsType(String osType)
    {
        this.osType = osType;
    }

    public String getOsType()
    {
        return osType;
    }

    public void setOsVersion(String osVersion)
    {
        this.osVersion = osVersion;
    }

    public String getOsVersion()
    {
        return osVersion;
    }

    public void setNetwork(Integer network)
    {
        this.network = network;
    }

    public Integer getNetwork()
    {
        return network;
    }

    public void setUserIp(String userIp)
    {
        this.userIp = userIp;
    }

    public String getUserIp()
    {
        return userIp;
    }

    public void setCityId(Integer cityId)
    {
        this.cityId = cityId;
    }

    public Integer getCityId()
    {
        return cityId;
    }

    public void setCountryId(Integer countryId)
    {
        this.countryId = countryId;
    }

    public Integer getCountryId()
    {
        return countryId;
    }

    public void setUserType(Integer userType)
    {
        this.userType = userType;
    }

    public Integer getUserType()
    {
        return userType;
    }

    public void setRequestId(String requestId)
    {
        this.requestId = requestId;
    }

    public String getRequestId()
    {
        return requestId;
    }

    public void setEventType(Integer eventType)
    {
        this.eventType = eventType;
    }

    public Integer getEventType()
    {
        return eventType;
    }

    public void setEventTime(Long eventTime)
    {
        this.eventTime = eventTime;
    }

    public Long getEventTime()
    {
        return eventTime;
    }

    public void setAdConfigId(Integer adConfigId)
    {
        this.adConfigId = adConfigId;
    }

    public Integer getAdConfigId()
    {
        return adConfigId;
    }

    public void setAdType(String adType)
    {
        this.adType = adType;
    }

    public String getAdType()
    {
        return adType;
    }

    public void setAdnId(String adnId)
    {
        this.adnId = adnId;
    }

    public String getAdnId()
    {
        return adnId;
    }

    public void setAdnAppId(String adnAppId)
    {
        this.adnAppId = adnAppId;
    }

    public String getAdnAppId()
    {
        return adnAppId;
    }

    public void setAdnAdSlotId(String adnAdSlotId)
    {
        this.adnAdSlotId = adnAdSlotId;
    }

    public String getAdnAdSlotId()
    {
        return adnAdSlotId;
    }

    public void setErrorCode(String errorCode)
    {
        this.errorCode = errorCode;
    }

    public String getErrorCode()
    {
        return errorCode;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setEcpmFen(Integer ecpmFen)
    {
        this.ecpmFen = ecpmFen;
    }

    public Integer getEcpmFen()
    {
        return ecpmFen;
    }

    public void setConvertType(Integer convertType)
    {
        this.convertType = convertType;
    }

    public Integer getConvertType()
    {
        return convertType;
    }

    public void setAdButton(Integer adButton)
    {
        this.adButton = adButton;
    }

    public Integer getAdButton()
    {
        return adButton;
    }

    public void setAdBrand(String adBrand)
    {
        this.adBrand = adBrand;
    }

    public String getAdBrand()
    {
        return adBrand;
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

    public void setUaLinkId(String uaLinkId)
    {
        this.uaLinkId = uaLinkId;
    }

    public String getUaLinkId()
    {
        return uaLinkId;
    }

    public void setUaLandingId(String uaLandingId)
    {
        this.uaLandingId = uaLandingId;
    }

    public String getUaLandingId()
    {
        return uaLandingId;
    }

    public void setUaSiteId(String uaSiteId)
    {
        this.uaSiteId = uaSiteId;
    }

    public String getUaSiteId()
    {
        return uaSiteId;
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

    public void setCreateTimeMilliUnix(Long createTimeMilliUnix)
    {
        this.createTimeMilliUnix = createTimeMilliUnix;
    }

    public Long getCreateTimeMilliUnix()
    {
        return createTimeMilliUnix;
    }

    public void setDbCreateTimeMilliUnix(Long dbCreateTimeMilliUnix)
    {
        this.dbCreateTimeMilliUnix = dbCreateTimeMilliUnix;
    }

    public Long getDbCreateTimeMilliUnix()
    {
        return dbCreateTimeMilliUnix;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("appId", getAppId())
            .append("appBundle", getAppBundle())
            .append("appVersion", getAppVersion())
            .append("qaPlatformVersion", getQaPlatformVersion())
            .append("engineVersion", getEngineVersion())
            .append("engineSubVersion", getEngineSubVersion())
            .append("deviceId", getDeviceId())
            .append("oaid", getOaid())
            .append("uuid", getUuid())
            .append("deviceBrand", getDeviceBrand())
            .append("deviceModel", getDeviceModel())
            .append("osType", getOsType())
            .append("osVersion", getOsVersion())
            .append("network", getNetwork())
            .append("userIp", getUserIp())
            .append("cityId", getCityId())
            .append("countryId", getCountryId())
            .append("userType", getUserType())
            .append("requestId", getRequestId())
            .append("eventType", getEventType())
            .append("eventTime", getEventTime())
            .append("adConfigId", getAdConfigId())
            .append("adType", getAdType())
            .append("adnId", getAdnId())
            .append("adnAppId", getAdnAppId())
            .append("adnAdSlotId", getAdnAdSlotId())
            .append("errorCode", getErrorCode())
            .append("msg", getMsg())
            .append("ecpmFen", getEcpmFen())
            .append("convertType", getConvertType())
            .append("adButton", getAdButton())
            .append("adBrand", getAdBrand())
            .append("uaTrackId", getUaTrackId())
            .append("uaAdvertiserId", getUaAdvertiserId())
            .append("sourceBundle", getSourceBundle())
            .append("uaChannelId", getUaChannelId())
            .append("uaLinkId", getUaLinkId())
            .append("uaLandingId", getUaLandingId())
            .append("uaSiteId", getUaSiteId())
            .append("uaAccountId", getUaAccountId())
            .append("uaPlanId", getUaPlanId())
            .append("uaGroupId", getUaGroupId())
            .append("uaCreativeId", getUaCreativeId())
            .append("createTimeMilliUnix", getCreateTimeMilliUnix())
            .append("dbCreateTimeMilliUnix", getDbCreateTimeMilliUnix())
            .toString();
    }
}
