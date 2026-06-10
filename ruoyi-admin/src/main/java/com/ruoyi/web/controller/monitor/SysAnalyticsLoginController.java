package com.ruoyi.web.controller.monitor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.ISysLogAnalyticsService;

/**
 * 日志分析 - 登录分析
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/analytics/login")
public class SysAnalyticsLoginController extends BaseController
{
    @Autowired
    private ISysLogAnalyticsService logAnalyticsService;

    /**
     * 登录趋势详细
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/trend")
    public AjaxResult trend(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "granularity", defaultValue = "day") String granularity)
    {
        return success(logAnalyticsService.selectLoginTrendDetail(startDate, endDate, granularity));
    }

    /**
     * 时段热力图
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/heatmap")
    public AjaxResult heatmap(@RequestParam(value = "timeRange", defaultValue = "week") String timeRange)
    {
        return success(logAnalyticsService.selectLoginHeatmap(timeRange));
    }

    /**
     * Top 活跃用户
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/top-users")
    public AjaxResult topUsers(
            @RequestParam(value = "timeRange", defaultValue = "week") String timeRange,
            @RequestParam(value = "limit", defaultValue = "10") int limit)
    {
        return success(logAnalyticsService.selectTopUsers(timeRange, limit));
    }

    /**
     * 地理分布详细
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/geo-distribution")
    public AjaxResult geoDistribution(@RequestParam(value = "timeRange", defaultValue = "week") String timeRange)
    {
        return success(logAnalyticsService.selectGeoDistributionDetail(timeRange));
    }

    /**
     * 异地登录检测
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/abnormal-location")
    public AjaxResult abnormalLocation(@RequestParam(value = "timeRange", defaultValue = "week") String timeRange)
    {
        return success(logAnalyticsService.selectAbnormalLocation(timeRange));
    }

    /**
     * 设备环境统计
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/device-stats")
    public AjaxResult deviceStats(@RequestParam(value = "timeRange", defaultValue = "month") String timeRange)
    {
        return success(logAnalyticsService.selectDeviceStats(timeRange));
    }

    /**
     * 安全预警分析
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/security-alerts")
    public AjaxResult securityAlerts(
            @RequestParam(value = "timeRange", defaultValue = "week") String timeRange,
            @RequestParam(value = "alertType", defaultValue = "all") String alertType)
    {
        return success(logAnalyticsService.selectSecurityAlerts(timeRange, alertType));
    }

    /**
     * 失败登录分析
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/failure-analysis")
    public AjaxResult failureAnalysis(@RequestParam(value = "timeRange", defaultValue = "week") String timeRange)
    {
        return success(logAnalyticsService.selectFailureAnalysis(timeRange));
    }
}
