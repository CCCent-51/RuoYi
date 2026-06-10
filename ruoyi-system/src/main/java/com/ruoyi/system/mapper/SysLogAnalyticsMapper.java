package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * 日志分析 数据层
 *
 * @author ruoyi
 */
public interface SysLogAnalyticsMapper
{
    /**
     * 查询登录统计（总登录数、成功数、失败数、活跃用户数）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    public Map<String, Object> selectLoginStats(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询操作统计（总操作数、成功数、异常数、平均响应时间）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    public Map<String, Object> selectOperationStats(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询登录趋势（按天/小时分组）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param granularity 时间粒度（hour/day/week/month）
     * @return 趋势数据列表
     */
    public List<Map<String, Object>> selectLoginTrend(@Param("startTime") String startTime,
                                                       @Param("endTime") String endTime,
                                                       @Param("granularity") String granularity);

    /**
     * 查询地理分布（按省份分组）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 省份分布数据
     */
    public List<Map<String, Object>> selectGeoDistribution(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询最近操作记录
     *
     * @param limit 返回条数
     * @return 操作记录列表
     */
    public List<Map<String, Object>> selectRecentOperations(@Param("limit") int limit);

    /**
     * 查询时段热力图数据
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 热力图数据
     */
    public List<Map<String, Object>> selectLoginHeatmap(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询Top活跃用户
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 返回条数
     * @return Top用户列表
     */
    public List<Map<String, Object>> selectTopUsers(@Param("startTime") String startTime,
                                                     @Param("endTime") String endTime,
                                                     @Param("limit") int limit);

    /**
     * 查询城市Top10
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 城市排名列表
     */
    public List<Map<String, Object>> selectCityTop10(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询异地登录检测
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异地登录列表
     */
    public List<Map<String, Object>> selectAbnormalLocationLogins(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询浏览器统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 浏览器统计列表
     */
    public List<Map<String, Object>> selectBrowserStats(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询操作系统统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 操作系统统计列表
     */
    public List<Map<String, Object>> selectOsStats(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询浏览器与操作系统交叉分析
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 交叉分析列表
     */
    public List<Map<String, Object>> selectBrowserOsCrossAnalysis(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询暴力破解检测（5分钟内失败5次以上）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 暴力破解预警列表
     */
    public List<Map<String, Object>> selectBruteForceAlerts(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询异常时段登录（凌晨23:00-05:00）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常时段登录列表
     */
    public List<Map<String, Object>> selectAbnormalTimeAlerts(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询失败原因统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 失败原因列表
     */
    public List<Map<String, Object>> selectFailureReasons(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询失败IP Top10
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 失败IP列表
     */
    public List<Map<String, Object>> selectFailedIpTop10(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询失败用户Top10
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 失败用户列表
     */
    public List<Map<String, Object>> selectFailedUserTop10(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询失败登录汇总
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 汇总数据
     */
    public Map<String, Object> selectFailureSummary(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 查询上一周期的登录统计（用于环比计算）
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    public Map<String, Object> selectLoginStatsForPeriod(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
