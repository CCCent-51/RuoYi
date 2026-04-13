package com.ruoyi.system.service;

import java.util.Map;

/**
 * 日志分析 服务层
 *
 * @author ruoyi
 */
public interface ISysLogAnalyticsService
{
    /**
     * 查询概览统计数据
     *
     * @param timeRange 时间范围（today/week/month/all）
     * @return 概览统计数据
     */
    public Map<String, Object> selectDashboardOverview(String timeRange);

    /**
     * 查询登录趋势（概览用）
     *
     * @param timeRange 时间范围
     * @param granularity 时间粒度
     * @return 登录趋势数据
     */
    public Map<String, Object> selectDashboardLoginTrend(String timeRange, String granularity);

    /**
     * 查询地理分布（概览用）
     *
     * @param timeRange 时间范围
     * @return 地理分布数据
     */
    public Map<String, Object> selectDashboardGeoDistribution(String timeRange);

    /**
     * 查询最近操作记录
     *
     * @param limit 返回条数
     * @return 最近操作数据
     */
    public Map<String, Object> selectRecentOperations(int limit);

    /**
     * 查询登录趋势详细
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param granularity 时间粒度
     * @return 登录趋势详细数据
     */
    public Map<String, Object> selectLoginTrendDetail(String startDate, String endDate, String granularity);

    /**
     * 查询时段热力图
     *
     * @param timeRange 时间范围
     * @return 热力图数据
     */
    public Map<String, Object> selectLoginHeatmap(String timeRange);

    /**
     * 查询Top活跃用户
     *
     * @param timeRange 时间范围
     * @param limit 返回条数
     * @return Top用户数据
     */
    public Map<String, Object> selectTopUsers(String timeRange, int limit);

    /**
     * 查询地理分布详细
     *
     * @param timeRange 时间范围
     * @return 地理分布详细数据
     */
    public Map<String, Object> selectGeoDistributionDetail(String timeRange);

    /**
     * 查询异地登录检测
     *
     * @param timeRange 时间范围
     * @return 异地登录数据
     */
    public Map<String, Object> selectAbnormalLocation(String timeRange);

    /**
     * 查询设备统计
     *
     * @param timeRange 时间范围
     * @return 设备统计数据
     */
    public Map<String, Object> selectDeviceStats(String timeRange);

    /**
     * 查询安全预警
     *
     * @param timeRange 时间范围
     * @param alertType 预警类型（bruteForce/abnormalTime/all）
     * @return 安全预警数据
     */
    public Map<String, Object> selectSecurityAlerts(String timeRange, String alertType);

    /**
     * 查询失败登录分析
     *
     * @param timeRange 时间范围
     * @return 失败登录分析数据
     */
    public Map<String, Object> selectFailureAnalysis(String timeRange);
}
