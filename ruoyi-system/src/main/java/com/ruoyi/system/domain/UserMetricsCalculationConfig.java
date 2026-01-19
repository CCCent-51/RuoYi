package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户指标计算配置类
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public class UserMetricsCalculationConfig
{
    private static final long serialVersionUID = 1L;

    /** 用户表扫描区间开始时间，整数，单位为秒，配置为正数X表示扫描用户表启动成功时间 >= "当前时间-X秒"的记录，-1则表示无该搜索条件 */
    private Integer userTablaScanBeginSeconds;

    /** 用户表扫描区间结束时间，整数，单位为秒，配置为正数Y表示扫描用户表启动成功时间 <= "当前时间-Y秒"的记录，-1则表示无该搜索条件 */
    private Integer userTablaScanEndSeconds;

    /** 用户表分页每次扫描大小 */
    private Integer userScanPageSize;

    /** 埋点表统计时间范围，整数，单位为秒，表示用埋点表数据统计用户的指标时，应选取多长时间间隔的数据 */
    private Integer calculateRangeSeconds;

    public UserMetricsCalculationConfig()
    {
    }

    public UserMetricsCalculationConfig(Integer userTablaScanBeginSeconds, Integer userTablaScanEndSeconds,
                                       Integer userScanPageSize, Integer calculateRangeSeconds)
    {
        this.userTablaScanBeginSeconds = userTablaScanBeginSeconds;
        this.userTablaScanEndSeconds = userTablaScanEndSeconds;
        this.userScanPageSize = userScanPageSize;
        this.calculateRangeSeconds = calculateRangeSeconds;
    }

    public void setUserTablaScanBeginSeconds(Integer userTablaScanBeginSeconds)
    {
        this.userTablaScanBeginSeconds = userTablaScanBeginSeconds;
    }

    public Integer getUserTablaScanBeginSeconds()
    {
        return userTablaScanBeginSeconds;
    }

    public void setUserTablaScanEndSeconds(Integer userTablaScanEndSeconds)
    {
        this.userTablaScanEndSeconds = userTablaScanEndSeconds;
    }

    public Integer getUserTablaScanEndSeconds()
    {
        return userTablaScanEndSeconds;
    }

    public void setUserScanPageSize(Integer userScanPageSize)
    {
        this.userScanPageSize = userScanPageSize;
    }

    public Integer getUserScanPageSize()
    {
        return userScanPageSize;
    }

    public void setCalculateRangeSeconds(Integer calculateRangeSeconds)
    {
        this.calculateRangeSeconds = calculateRangeSeconds;
    }

    public Integer getCalculateRangeSeconds()
    {
        return calculateRangeSeconds;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("userTablaScanBeginSeconds", getUserTablaScanBeginSeconds())
            .append("userTablaScanEndSeconds", getUserTablaScanEndSeconds())
            .append("userScanPageSize", getUserScanPageSize())
            .append("calculateRangeSeconds", getCalculateRangeSeconds())
            .toString();
    }
}
