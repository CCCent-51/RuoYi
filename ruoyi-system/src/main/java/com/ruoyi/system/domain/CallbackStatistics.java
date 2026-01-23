package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 回传统计表对象 callback_statistics
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public class CallbackStatistics extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 推广链接ID：对应埋点表的UAlinkID */
    @Excel(name = "推广链接ID")
    private String uaLinkId;

    /** 推广广告组ID：对应埋点表的UAgroupID */
    @Excel(name = "推广广告组ID")
    private String uaGroupId;

    /** 推广创意ID：对应埋点表的UAcreativeID */
    @Excel(name = "推广创意ID")
    private String uaCreativeId;

    /** 维度key：标识当前记录是什么维度，暂时是ua_link_id和ua_group_id字段用下划线拼接起来的字符串，未来可能扩展 */
    @Excel(name = "维度key")
    private String dimensionKey;

    /** 回传日期：yyyyMMdd格式的固定8位的日期数字，比如：20250105 */
    @Excel(name = "回传日期")
    private Integer callbackDate;

    /** 当前预估ecpm总和：单位为"分"，整数类型，默认为0，逻辑为相同维度下埋点表的曝光事件的ecpmFen总和 */
    @Excel(name = "当前预估ecpm总和")
    private Integer totalEcpmFen;

    /** 回传系数：回传系数值，格式为整数，默认为0 */
    @Excel(name = "回传系数")
    private Integer callbackCoefficient;

    /** 需回传总数：需要回传的人数总和，整数类型，默认为0。公式为：当前预估ecpm总和/（回传系数*1000），向上取整 */
    @Excel(name = "需回传总数")
    private Integer needCallbackTotal;

    /** 已回传数：记录当前已回传个数。整数，默认为0 */
    @Excel(name = "已回传数")
    private Integer callbackedCount;

    /** 创建时间戳，秒级Unix时间戳 */
    @Excel(name = "创建时间戳")
    private Integer createTimeUnix;

    /** 更新时间戳，秒级Unix时间戳 */
    @Excel(name = "更新时间戳")
    private Integer updateTimeUnix;

    /** 是否有效：1-有效，null-删除 */
    @Excel(name = "是否有效")
    private Integer valid;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setUaLinkId(String uaLinkId)
    {
        this.uaLinkId = uaLinkId;
    }

    public String getUaLinkId()
    {
        return uaLinkId;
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

    public void setDimensionKey(String dimensionKey)
    {
        this.dimensionKey = dimensionKey;
    }

    public String getDimensionKey()
    {
        return dimensionKey;
    }

    public void setCallbackDate(Integer callbackDate)
    {
        this.callbackDate = callbackDate;
    }

    public Integer getCallbackDate()
    {
        return callbackDate;
    }

    public void setTotalEcpmFen(Integer totalEcpmFen)
    {
        this.totalEcpmFen = totalEcpmFen;
    }

    public Integer getTotalEcpmFen()
    {
        return totalEcpmFen;
    }

    public void setCallbackCoefficient(Integer callbackCoefficient)
    {
        this.callbackCoefficient = callbackCoefficient;
    }

    public Integer getCallbackCoefficient()
    {
        return callbackCoefficient;
    }

    public void setNeedCallbackTotal(Integer needCallbackTotal)
    {
        this.needCallbackTotal = needCallbackTotal;
    }

    public Integer getNeedCallbackTotal()
    {
        return needCallbackTotal;
    }

    public void setCallbackedCount(Integer callbackedCount)
    {
        this.callbackedCount = callbackedCount;
    }

    public Integer getCallbackedCount()
    {
        return callbackedCount;
    }

    public void setCreateTimeUnix(Integer createTimeUnix)
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Integer getCreateTimeUnix()
    {
        return createTimeUnix;
    }

    public void setUpdateTimeUnix(Integer updateTimeUnix)
    {
        this.updateTimeUnix = updateTimeUnix;
    }

    public Integer getUpdateTimeUnix()
    {
        return updateTimeUnix;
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
            .append("uaLinkId", getUaLinkId())
            .append("uaGroupId", getUaGroupId())
            .append("uaCreativeId", getUaCreativeId())
            .append("dimensionKey", getDimensionKey())
            .append("callbackDate", getCallbackDate())
            .append("totalEcpmFen", getTotalEcpmFen())
            .append("callbackCoefficient", getCallbackCoefficient())
            .append("needCallbackTotal", getNeedCallbackTotal())
            .append("callbackedCount", getCallbackedCount())
            .append("createTimeUnix", getCreateTimeUnix())
            .append("updateTimeUnix", getUpdateTimeUnix())
            .append("valid", getValid())
            .toString();
    }
}
