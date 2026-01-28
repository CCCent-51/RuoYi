package com.ruoyi.web.controller.open.dto;

import java.io.Serializable;

/**
 * 单条埋点事件入参（所有字段类型均为字符串，服务端负责类型转换）
 *
 * 注意：投放相关字段（如 UAxxx、oaid、userIp、requestID 等）不在此 DTO 中传入，
 * 统一由 originalDeliveryParams 解析后覆盖写入。
 */
public class EventTrackingMetricDTO implements Serializable
{
    private static final long serialVersionUID = 1L;

    // ===== 字符串字段 =====
    private String appBundle;
    private String appVersion;
    private String engineVersion;
    private String engineSubVersion;
    private String deviceID;
    private String uuid;
    private String deviceBrand;
    private String deviceModel;
    private String osType;
    private String osVersion;
    private String adType;
    private String adnID;
    private String adnAppID;
    private String adnAdSlotID;
    private String errorCode;
    private String msg;
    private String adBrand;
    private String sourceBundle;

    // ===== 数值字段（仍用字符串承载，服务端转换）=====
    private String appID;
    private String QAplatformVersion;
    private String network;
    private String cityID;
    private String countryID;
    private String userType;
    private String eventType;
    private String eventTime;
    private String adConfigID;
    private String ecpmFen;
    private String convertType;
    private String adButton;

    public String getAppBundle()
    {
        return appBundle;
    }

    public void setAppBundle(String appBundle)
    {
        this.appBundle = appBundle;
    }

    public String getAppVersion()
    {
        return appVersion;
    }

    public void setAppVersion(String appVersion)
    {
        this.appVersion = appVersion;
    }

    public String getEngineVersion()
    {
        return engineVersion;
    }

    public void setEngineVersion(String engineVersion)
    {
        this.engineVersion = engineVersion;
    }

    public String getEngineSubVersion()
    {
        return engineSubVersion;
    }

    public void setEngineSubVersion(String engineSubVersion)
    {
        this.engineSubVersion = engineSubVersion;
    }

    public String getDeviceID()
    {
        return deviceID;
    }

    public void setDeviceID(String deviceID)
    {
        this.deviceID = deviceID;
    }

    public String getUuid()
    {
        return uuid;
    }

    public void setUuid(String uuid)
    {
        this.uuid = uuid;
    }

    public String getDeviceBrand()
    {
        return deviceBrand;
    }

    public void setDeviceBrand(String deviceBrand)
    {
        this.deviceBrand = deviceBrand;
    }

    public String getDeviceModel()
    {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel)
    {
        this.deviceModel = deviceModel;
    }

    public String getOsType()
    {
        return osType;
    }

    public void setOsType(String osType)
    {
        this.osType = osType;
    }

    public String getOsVersion()
    {
        return osVersion;
    }

    public void setOsVersion(String osVersion)
    {
        this.osVersion = osVersion;
    }

    public String getAdType()
    {
        return adType;
    }

    public void setAdType(String adType)
    {
        this.adType = adType;
    }

    public String getAdnID()
    {
        return adnID;
    }

    public void setAdnID(String adnID)
    {
        this.adnID = adnID;
    }

    public String getAdnAppID()
    {
        return adnAppID;
    }

    public void setAdnAppID(String adnAppID)
    {
        this.adnAppID = adnAppID;
    }

    public String getAdnAdSlotID()
    {
        return adnAdSlotID;
    }

    public void setAdnAdSlotID(String adnAdSlotID)
    {
        this.adnAdSlotID = adnAdSlotID;
    }

    public String getErrorCode()
    {
        return errorCode;
    }

    public void setErrorCode(String errorCode)
    {
        this.errorCode = errorCode;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

    public String getAdBrand()
    {
        return adBrand;
    }

    public void setAdBrand(String adBrand)
    {
        this.adBrand = adBrand;
    }

    public String getSourceBundle()
    {
        return sourceBundle;
    }

    public void setSourceBundle(String sourceBundle)
    {
        this.sourceBundle = sourceBundle;
    }

    public String getAppID()
    {
        return appID;
    }

    public void setAppID(String appID)
    {
        this.appID = appID;
    }

    public String getQAplatformVersion()
    {
        return QAplatformVersion;
    }

    public void setQAplatformVersion(String QAplatformVersion)
    {
        this.QAplatformVersion = QAplatformVersion;
    }

    public String getNetwork()
    {
        return network;
    }

    public void setNetwork(String network)
    {
        this.network = network;
    }

    public String getCityID()
    {
        return cityID;
    }

    public void setCityID(String cityID)
    {
        this.cityID = cityID;
    }

    public String getCountryID()
    {
        return countryID;
    }

    public void setCountryID(String countryID)
    {
        this.countryID = countryID;
    }

    public String getUserType()
    {
        return userType;
    }

    public void setUserType(String userType)
    {
        this.userType = userType;
    }

    public String getEventType()
    {
        return eventType;
    }

    public void setEventType(String eventType)
    {
        this.eventType = eventType;
    }

    public String getEventTime()
    {
        return eventTime;
    }

    public void setEventTime(String eventTime)
    {
        this.eventTime = eventTime;
    }

    public String getAdConfigID()
    {
        return adConfigID;
    }

    public void setAdConfigID(String adConfigID)
    {
        this.adConfigID = adConfigID;
    }

    public String getEcpmFen()
    {
        return ecpmFen;
    }

    public void setEcpmFen(String ecpmFen)
    {
        this.ecpmFen = ecpmFen;
    }

    public String getConvertType()
    {
        return convertType;
    }

    public void setConvertType(String convertType)
    {
        this.convertType = convertType;
    }

    public String getAdButton()
    {
        return adButton;
    }

    public void setAdButton(String adButton)
    {
        this.adButton = adButton;
    }
}

