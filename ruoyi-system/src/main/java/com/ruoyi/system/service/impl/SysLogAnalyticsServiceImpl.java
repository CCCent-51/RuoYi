package com.ruoyi.system.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.mapper.SysLogAnalyticsMapper;
import com.ruoyi.system.service.ISysLogAnalyticsService;

/**
 * 日志分析 服务层处理
 *
 * @author ruoyi
 */
@Service
public class SysLogAnalyticsServiceImpl implements ISysLogAnalyticsService
{
    @Autowired
    private SysLogAnalyticsMapper logAnalyticsMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 根据timeRange计算时间范围
     */
    private String[] getTimeRange(String timeRange)
    {
        LocalDate now = LocalDate.now();
        String startTime;
        String endTime = now.plusDays(1).format(DATE_FORMATTER) + " 00:00:00";

        switch (StringUtils.isEmpty(timeRange) ? "today" : timeRange)
        {
            case "week":
                startTime = now.minusDays(7).format(DATE_FORMATTER) + " 00:00:00";
                break;
            case "month":
                startTime = now.minusDays(30).format(DATE_FORMATTER) + " 00:00:00";
                break;
            case "all":
                startTime = "";
                endTime = "";
                break;
            case "today":
            default:
                startTime = now.format(DATE_FORMATTER) + " 00:00:00";
                break;
        }
        return new String[] { startTime, endTime };
    }

    /**
     * 根据timeRange计算上一周期的时间范围（用于环比）
     */
    private String[] getPreviousPeriodRange(String timeRange)
    {
        LocalDate now = LocalDate.now();
        String startTime;
        String endTime;

        switch (StringUtils.isEmpty(timeRange) ? "today" : timeRange)
        {
            case "week":
                startTime = now.minusDays(14).format(DATE_FORMATTER) + " 00:00:00";
                endTime = now.minusDays(7).format(DATE_FORMATTER) + " 00:00:00";
                break;
            case "month":
                startTime = now.minusDays(60).format(DATE_FORMATTER) + " 00:00:00";
                endTime = now.minusDays(30).format(DATE_FORMATTER) + " 00:00:00";
                break;
            case "today":
            default:
                startTime = now.minusDays(1).format(DATE_FORMATTER) + " 00:00:00";
                endTime = now.format(DATE_FORMATTER) + " 00:00:00";
                break;
        }
        return new String[] { startTime, endTime };
    }

    /**
     * 计算环比变化百分比
     */
    private String calcCompare(Object current, Object previous)
    {
        double cur = toDouble(current);
        double prev = toDouble(previous);
        if (prev == 0)
        {
            return cur > 0 ? "+100%" : "0%";
        }
        double change = (cur - prev) / prev * 100;
        String prefix = change >= 0 ? "+" : "";
        return prefix + String.format("%.1f%%", change);
    }

    private double toDouble(Object obj)
    {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        try { return Double.parseDouble(obj.toString()); } catch (Exception e) { return 0; }
    }

    private long toLong(Object obj)
    {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).longValue();
        try { return Long.parseLong(obj.toString()); } catch (Exception e) { return 0; }
    }

    @Override
    public Map<String, Object> selectDashboardOverview(String timeRange)
    {
        String[] range = getTimeRange(timeRange);
        String[] prevRange = getPreviousPeriodRange(timeRange);

        // 当前周期登录统计
        Map<String, Object> loginStats = logAnalyticsMapper.selectLoginStats(range[0], range[1]);
        if (loginStats == null) loginStats = new HashMap<>();

        // 上一周期登录统计（用于环比）
        Map<String, Object> prevLoginStats = logAnalyticsMapper.selectLoginStatsForPeriod(prevRange[0], prevRange[1]);
        if (prevLoginStats == null) prevLoginStats = new HashMap<>();

        // 操作统计
        Map<String, Object> operStats = logAnalyticsMapper.selectOperationStats(range[0], range[1]);
        if (operStats == null) operStats = new HashMap<>();

        // 构建环比数据
        Map<String, String> compareLastPeriod = new HashMap<>();
        compareLastPeriod.put("totalLogins", calcCompare(loginStats.get("totalLogins"), prevLoginStats.get("totalLogins")));
        compareLastPeriod.put("successRate", calcCompare(loginStats.get("successRate"), prevLoginStats.get("successRate")));

        // 组装登录统计
        Map<String, Object> loginResult = new HashMap<>();
        loginResult.put("totalLogins", toLong(loginStats.get("totalLogins")));
        loginResult.put("successRate", toDouble(loginStats.get("successRate")));
        loginResult.put("activeUsers", toLong(loginStats.get("activeUsers")));
        loginResult.put("failedLogins", toLong(loginStats.get("failedLogins")));
        loginResult.put("compareLastPeriod", compareLastPeriod);

        // 组装操作统计
        Map<String, Object> operResult = new HashMap<>();
        operResult.put("totalOperations", toLong(operStats.get("totalOperations")));
        operResult.put("successRate", toDouble(operStats.get("successRate")));
        operResult.put("avgResponseTime", toLong(operStats.get("avgResponseTime")));
        operResult.put("abnormalCount", toLong(operStats.get("abnormalCount")));

        Map<String, Object> data = new HashMap<>();
        data.put("loginStats", loginResult);
        data.put("operationStats", operResult);
        return data;
    }

    @Override
    public Map<String, Object> selectDashboardLoginTrend(String timeRange, String granularity)
    {
        String[] range = getTimeRange(timeRange);
        if (StringUtils.isEmpty(granularity))
        {
            granularity = "today".equals(timeRange) ? "hour" : "day";
        }

        List<Map<String, Object>> trendList = logAnalyticsMapper.selectLoginTrend(range[0], range[1], granularity);

        List<String> xAxis = new ArrayList<>();
        List<Long> successData = new ArrayList<>();
        List<Long> failData = new ArrayList<>();

        for (Map<String, Object> item : trendList)
        {
            xAxis.add(String.valueOf(item.get("date")));
            successData.add(toLong(item.get("successCount")));
            failData.add(toLong(item.get("failCount")));
        }

        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> successSeries = new HashMap<>();
        successSeries.put("name", "成功登录");
        successSeries.put("data", successData);
        series.add(successSeries);

        Map<String, Object> failSeries = new HashMap<>();
        failSeries.put("name", "失败登录");
        failSeries.put("data", failData);
        series.add(failSeries);

        Map<String, Object> data = new HashMap<>();
        data.put("xAxis", xAxis);
        data.put("series", series);
        return data;
    }

    @Override
    public Map<String, Object> selectDashboardGeoDistribution(String timeRange)
    {
        String[] range = getTimeRange(timeRange);
        List<Map<String, Object>> provinceData = logAnalyticsMapper.selectGeoDistribution(range[0], range[1]);

        Map<String, Object> data = new HashMap<>();
        data.put("provinceData", provinceData);
        return data;
    }

    @Override
    public Map<String, Object> selectRecentOperations(int limit)
    {
        if (limit <= 0) limit = 10;
        List<Map<String, Object>> operations = logAnalyticsMapper.selectRecentOperations(limit);

        Map<String, Object> data = new HashMap<>();
        data.put("operations", operations);
        return data;
    }

    @Override
    public Map<String, Object> selectLoginTrendDetail(String startDate, String endDate, String granularity)
    {
        String startTime = StringUtils.isNotEmpty(startDate) ? startDate + " 00:00:00" : "";
        String endTime = StringUtils.isNotEmpty(endDate) ? endDate + " 23:59:59" : "";

        if (StringUtils.isEmpty(granularity))
        {
            granularity = "day";
        }

        List<Map<String, Object>> trendList = logAnalyticsMapper.selectLoginTrend(startTime, endTime, granularity);

        List<String> xAxis = new ArrayList<>();
        List<Long> successData = new ArrayList<>();
        List<Long> failData = new ArrayList<>();

        long totalLogins = 0;
        long peakCount = 0;
        String peakDay = "";

        for (Map<String, Object> item : trendList)
        {
            String date = String.valueOf(item.get("date"));
            long success = toLong(item.get("successCount"));
            long fail = toLong(item.get("failCount"));
            long dayTotal = success + fail;

            xAxis.add(date);
            successData.add(success);
            failData.add(fail);

            totalLogins += dayTotal;
            if (dayTotal > peakCount)
            {
                peakCount = dayTotal;
                peakDay = date;
            }
        }

        // 趋势数据
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Object> successSeries = new HashMap<>();
        successSeries.put("name", "成功登录");
        successSeries.put("data", successData);
        series.add(successSeries);

        Map<String, Object> failSeries = new HashMap<>();
        failSeries.put("name", "失败登录");
        failSeries.put("data", failData);
        series.add(failSeries);

        Map<String, Object> trend = new HashMap<>();
        trend.put("xAxis", xAxis);
        trend.put("series", series);

        // 汇总数据
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalLogins", totalLogins);
        summary.put("avgDailyLogins", trendList.isEmpty() ? 0 : totalLogins / trendList.size());
        summary.put("peakDay", peakDay);
        summary.put("peakCount", peakCount);

        Map<String, Object> data = new HashMap<>();
        data.put("trend", trend);
        data.put("summary", summary);
        return data;
    }

    @Override
    public Map<String, Object> selectLoginHeatmap(String timeRange)
    {
        String[] range = getTimeRange(StringUtils.isEmpty(timeRange) ? "week" : timeRange);
        List<Map<String, Object>> heatmapData = logAnalyticsMapper.selectLoginHeatmap(range[0], range[1]);

        // 转换DAYOFWEEK（MySQL: 1=周日, 2=周一...7=周六）为接口要求的（1=周一...7=周日）
        List<Map<String, Object>> convertedData = new ArrayList<>();
        for (Map<String, Object> item : heatmapData)
        {
            Map<String, Object> converted = new HashMap<>();
            int mysqlDay = ((Number) item.get("day")).intValue();
            // MySQL DAYOFWEEK: 1=Sun, 2=Mon, ..., 7=Sat -> 转换为 1=Mon, ..., 7=Sun
            int day = mysqlDay == 1 ? 7 : mysqlDay - 1;
            converted.put("day", day);
            converted.put("hour", item.get("hour"));
            converted.put("value", item.get("value"));
            convertedData.add(converted);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("heatmapData", convertedData);
        return data;
    }

    @Override
    public Map<String, Object> selectTopUsers(String timeRange, int limit)
    {
        String[] range = getTimeRange(timeRange);
        if (limit <= 0) limit = 10;
        List<Map<String, Object>> topUsers = logAnalyticsMapper.selectTopUsers(range[0], range[1], limit);

        Map<String, Object> data = new HashMap<>();
        data.put("topUsers", topUsers);
        return data;
    }

    @Override
    public Map<String, Object> selectGeoDistributionDetail(String timeRange)
    {
        String[] range = getTimeRange(timeRange);

        // 省份数据
        List<Map<String, Object>> provinceData = logAnalyticsMapper.selectGeoDistribution(range[0], range[1]);

        // 城市Top10
        List<Map<String, Object>> cityTop10Raw = logAnalyticsMapper.selectCityTop10(range[0], range[1]);

        // 计算总数和百分比
        long totalCount = 0;
        for (Map<String, Object> item : cityTop10Raw)
        {
            totalCount += toLong(item.get("count"));
        }

        List<Map<String, Object>> cityTop10 = new ArrayList<>();
        for (Map<String, Object> item : cityTop10Raw)
        {
            Map<String, Object> city = new HashMap<>();
            city.put("city", item.get("city"));
            long count = toLong(item.get("count"));
            city.put("count", count);
            city.put("percentage", totalCount > 0 ? Math.round(count * 1000.0 / totalCount) / 10.0 : 0);
            cityTop10.add(city);
        }

        // 汇总
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalLocations", provinceData.size());
        if (!provinceData.isEmpty())
        {
            summary.put("topLocation", provinceData.get(0).get("name"));
            summary.put("topLocationCount", provinceData.get(0).get("value"));
        }
        else
        {
            summary.put("topLocation", "");
            summary.put("topLocationCount", 0);
        }

        Map<String, Object> mapData = new HashMap<>();
        mapData.put("provinceData", provinceData);

        Map<String, Object> data = new HashMap<>();
        data.put("mapData", mapData);
        data.put("cityTop10", cityTop10);
        data.put("summary", summary);
        return data;
    }

    @Override
    public Map<String, Object> selectAbnormalLocation(String timeRange)
    {
        String[] range = getTimeRange(timeRange);
        List<Map<String, Object>> abnormalLogins = logAnalyticsMapper.selectAbnormalLocationLogins(range[0], range[1]);

        // 统计风险等级
        int high = 0, medium = 0;
        for (Map<String, Object> item : abnormalLogins)
        {
            String level = String.valueOf(item.get("riskLevel"));
            if ("high".equals(level)) high++;
            else medium++;
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", abnormalLogins.size());
        summary.put("high", high);
        summary.put("medium", medium);

        Map<String, Object> data = new HashMap<>();
        data.put("abnormalLogins", abnormalLogins);
        data.put("summary", summary);
        return data;
    }

    @Override
    public Map<String, Object> selectDeviceStats(String timeRange)
    {
        String[] range = getTimeRange(timeRange);

        List<Map<String, Object>> browsers = logAnalyticsMapper.selectBrowserStats(range[0], range[1]);
        List<Map<String, Object>> os = logAnalyticsMapper.selectOsStats(range[0], range[1]);
        List<Map<String, Object>> crossAnalysis = logAnalyticsMapper.selectBrowserOsCrossAnalysis(range[0], range[1]);

        Map<String, Object> data = new HashMap<>();
        data.put("browsers", browsers);
        data.put("os", os);
        data.put("crossAnalysis", crossAnalysis);
        return data;
    }

    @Override
    public Map<String, Object> selectSecurityAlerts(String timeRange, String alertType)
    {
        String[] range = getTimeRange(timeRange);

        List<Map<String, Object>> alerts = new ArrayList<>();

        boolean queryBruteForce = "all".equals(alertType) || "bruteForce".equals(alertType) || StringUtils.isEmpty(alertType);
        boolean queryAbnormalTime = "all".equals(alertType) || "abnormalTime".equals(alertType) || StringUtils.isEmpty(alertType);
        boolean queryAbnormalLocation = "all".equals(alertType) || "abnormalLocation".equals(alertType);

        if (queryBruteForce)
        {
            List<Map<String, Object>> bruteForceAlerts = logAnalyticsMapper.selectBruteForceAlerts(range[0], range[1]);
            for (Map<String, Object> alert : bruteForceAlerts)
            {
                alert.put("type", "bruteForce");
                alert.put("timeWindow", "5分钟内");
                alerts.add(alert);
            }
        }

        if (queryAbnormalTime)
        {
            List<Map<String, Object>> abnormalTimeAlerts = logAnalyticsMapper.selectAbnormalTimeAlerts(range[0], range[1]);
            for (Map<String, Object> alert : abnormalTimeAlerts)
            {
                alert.put("type", "abnormalTime");
                alerts.add(alert);
            }
        }

        if (queryAbnormalLocation)
        {
            List<Map<String, Object>> abnormalLocationAlerts = logAnalyticsMapper.selectAbnormalLocationLogins(range[0], range[1]);
            for (Map<String, Object> alert : abnormalLocationAlerts)
            {
                alert.put("type", "abnormalLocation");
                alert.put("level", alert.get("riskLevel"));
                alerts.add(alert);
            }
        }

        // 统计各级别数量
        int high = 0, medium = 0, low = 0;
        for (Map<String, Object> alert : alerts)
        {
            String level = String.valueOf(alert.get("level"));
            switch (level)
            {
                case "high": high++; break;
                case "medium": medium++; break;
                case "low": low++; break;
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", alerts.size());
        summary.put("high", high);
        summary.put("medium", medium);
        summary.put("low", low);

        Map<String, Object> data = new HashMap<>();
        data.put("alerts", alerts);
        data.put("summary", summary);
        return data;
    }

    @Override
    public Map<String, Object> selectFailureAnalysis(String timeRange)
    {
        String[] range = getTimeRange(timeRange);

        List<Map<String, Object>> failureReasons = logAnalyticsMapper.selectFailureReasons(range[0], range[1]);
        List<Map<String, Object>> failedIpTop10 = logAnalyticsMapper.selectFailedIpTop10(range[0], range[1]);
        List<Map<String, Object>> failedUserTop10 = logAnalyticsMapper.selectFailedUserTop10(range[0], range[1]);
        Map<String, Object> summary = logAnalyticsMapper.selectFailureSummary(range[0], range[1]);
        if (summary == null) summary = new HashMap<>();

        Map<String, Object> data = new HashMap<>();
        data.put("failureReasons", failureReasons);
        data.put("failedIpTop10", failedIpTop10);
        data.put("failedUserTop10", failedUserTop10);
        data.put("summary", summary);
        return data;
    }
}
