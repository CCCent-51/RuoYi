package com.ruoyi.system.domain.dto;

/**
 * 回传列表查询参数
 */
public class CallbackListQueryDTO
{
    private String uaLinkId;
    private String uaGroupId;
    private String sourceBundle;
    private String excludeSourceBundle;

    /** >= 最大ECPM(分) */
    private Integer minMaxEcpmFen;

    /** >= 平均ECPM(分) */
    private Integer minAvgEcpmFen;

    /** >= ARPU(分) */
    private Integer minArpuFen;

    /** >= 展示次数 */
    private Integer minExposureCount;

    /** >= 点击数 */
    private Integer minClickCount;

    /** 启动成功时间-开始（秒级时间戳） */
    private Integer launchSuccessTimeStart;

    /** 启动成功时间-结束（秒级时间戳） */
    private Integer launchSuccessTimeEnd;

    /** 计算完成：Y/N */
    private String calcCompleted;

    /** 回传方式：1/2/null */
    private Integer callbackType;

    /** 推送状态：Y/N */
    private String callbacked;

    /** 用户分层：整数，精确匹配 */
    private Integer userLevel;

    public String getUaLinkId()
    {
        return uaLinkId;
    }

    public void setUaLinkId(String uaLinkId)
    {
        this.uaLinkId = uaLinkId;
    }

    public String getUaGroupId()
    {
        return uaGroupId;
    }

    public void setUaGroupId(String uaGroupId)
    {
        this.uaGroupId = uaGroupId;
    }

    public String getSourceBundle()
    {
        return sourceBundle;
    }

    public void setSourceBundle(String sourceBundle)
    {
        this.sourceBundle = sourceBundle;
    }

    public String getExcludeSourceBundle()
    {
        return excludeSourceBundle;
    }

    public void setExcludeSourceBundle(String excludeSourceBundle)
    {
        this.excludeSourceBundle = excludeSourceBundle;
    }

    public Integer getMinMaxEcpmFen()
    {
        return minMaxEcpmFen;
    }

    public void setMinMaxEcpmFen(Integer minMaxEcpmFen)
    {
        this.minMaxEcpmFen = minMaxEcpmFen;
    }

    public Integer getMinAvgEcpmFen()
    {
        return minAvgEcpmFen;
    }

    public void setMinAvgEcpmFen(Integer minAvgEcpmFen)
    {
        this.minAvgEcpmFen = minAvgEcpmFen;
    }

    public Integer getMinArpuFen()
    {
        return minArpuFen;
    }

    public void setMinArpuFen(Integer minArpuFen)
    {
        this.minArpuFen = minArpuFen;
    }

    public Integer getMinExposureCount()
    {
        return minExposureCount;
    }

    public void setMinExposureCount(Integer minExposureCount)
    {
        this.minExposureCount = minExposureCount;
    }

    public Integer getMinClickCount()
    {
        return minClickCount;
    }

    public void setMinClickCount(Integer minClickCount)
    {
        this.minClickCount = minClickCount;
    }

    public Integer getLaunchSuccessTimeStart()
    {
        return launchSuccessTimeStart;
    }

    public void setLaunchSuccessTimeStart(Integer launchSuccessTimeStart)
    {
        this.launchSuccessTimeStart = launchSuccessTimeStart;
    }

    public Integer getLaunchSuccessTimeEnd()
    {
        return launchSuccessTimeEnd;
    }

    public void setLaunchSuccessTimeEnd(Integer launchSuccessTimeEnd)
    {
        this.launchSuccessTimeEnd = launchSuccessTimeEnd;
    }

    public String getCalcCompleted()
    {
        return calcCompleted;
    }

    public void setCalcCompleted(String calcCompleted)
    {
        this.calcCompleted = calcCompleted;
    }

    public Integer getCallbackType()
    {
        return callbackType;
    }

    public void setCallbackType(Integer callbackType)
    {
        this.callbackType = callbackType;
    }

    public String getCallbacked()
    {
        return callbacked;
    }

    public void setCallbacked(String callbacked)
    {
        this.callbacked = callbacked;
    }

    public Integer getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(Integer userLevel) {
        this.userLevel = userLevel;
    }
}

