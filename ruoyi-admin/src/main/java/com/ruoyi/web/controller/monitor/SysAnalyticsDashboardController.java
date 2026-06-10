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
 * 日志分析 - 概览统计
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/analytics/dashboard")
public class SysAnalyticsDashboardController extends BaseController
{
    @Autowired
    private ISysLogAnalyticsService logAnalyticsService;

    /**
     * 概览统计
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/overview")
    public AjaxResult overview(@RequestParam(value = "timeRange", defaultValue = "today") String timeRange)
    {
        return success(logAnalyticsService.selectDashboardOverview(timeRange));
    }

    /**
     * 登录趋势（概览用）
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/login-trend")
    public AjaxResult loginTrend(
            @RequestParam(value = "timeRange", defaultValue = "week") String timeRange,
            @RequestParam(value = "granularity", required = false) String granularity)
    {
        return success(logAnalyticsService.selectDashboardLoginTrend(timeRange, granularity));
    }

    /**
     * 地理分布（概览用）
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/geo-distribution")
    public AjaxResult geoDistribution(@RequestParam(value = "timeRange", defaultValue = "week") String timeRange)
    {
        return success(logAnalyticsService.selectDashboardGeoDistribution(timeRange));
    }

    /**
     * 实时操作流
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/recent-operations")
    public AjaxResult recentOperations(@RequestParam(value = "limit", defaultValue = "10") int limit)
    {
        return success(logAnalyticsService.selectRecentOperations(limit));
    }
}
