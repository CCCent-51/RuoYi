package com.ruoyi.system.domain.vo;

import java.util.List;
import java.util.Map;

/**
 * 手动推送结果
 */
public class CallbackPushResultVO
{
    private Integer total;

    private Integer successCount;

    private Integer failCount;

    private Integer skipCount;

    private List<Long> successIds;

    private List<Long> skipIds;

    /**
     * key: 失败原因；value: 失败记录id列表
     */
    private Map<String, List<Long>> failGroups;

    public Integer getTotal()
    {
        return total;
    }

    public void setTotal(Integer total)
    {
        this.total = total;
    }

    public Integer getSuccessCount()
    {
        return successCount;
    }

    public void setSuccessCount(Integer successCount)
    {
        this.successCount = successCount;
    }

    public Integer getFailCount()
    {
        return failCount;
    }

    public void setFailCount(Integer failCount)
    {
        this.failCount = failCount;
    }

    public Integer getSkipCount()
    {
        return skipCount;
    }

    public void setSkipCount(Integer skipCount)
    {
        this.skipCount = skipCount;
    }

    public List<Long> getSuccessIds()
    {
        return successIds;
    }

    public void setSuccessIds(List<Long> successIds)
    {
        this.successIds = successIds;
    }

    public List<Long> getSkipIds()
    {
        return skipIds;
    }

    public void setSkipIds(List<Long> skipIds)
    {
        this.skipIds = skipIds;
    }

    public Map<String, List<Long>> getFailGroups()
    {
        return failGroups;
    }

    public void setFailGroups(Map<String, List<Long>> failGroups)
    {
        this.failGroups = failGroups;
    }
}
