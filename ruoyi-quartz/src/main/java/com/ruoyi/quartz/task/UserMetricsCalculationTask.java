package com.ruoyi.quartz.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.system.domain.UserMetricsCalculationConfig;
import com.ruoyi.system.service.IUserMetricsCalculationService;

/**
 * 用户指标计算定时任务
 *
 * @author ruoyi
 * @date 2025-01-18
 */
@Component("userMetricsCalculationTask")
public class UserMetricsCalculationTask
{
    private static final Logger log = LoggerFactory.getLogger(UserMetricsCalculationTask.class);

    @Autowired
    private IUserMetricsCalculationService userMetricsCalculationService;

    /**
     * 执行用户指标计算任务（默认配置）
     * 定时任务配置参数：
     * - userTablaScanBeginSeconds: 1200 (扫描20分钟内的用户)
     * - userTablaScanEndSeconds: 120 (扫描2分钟前的用户，避免处理正在进行中的数据)
     * - userScanPageSize: 100 (每页处理100个用户)
     * - calculateRangeSeconds: 120 (统计2分钟内的埋点数据)
     */
    public void executeDefault()
    {
        UserMetricsCalculationConfig config = new UserMetricsCalculationConfig(1200, 120, 100, 120);
        log.info("UserMetricsCalculationTask.executeDefault# 触发用户指标计算任务（默认配置），config={}", config);
        executeWithConfig(config);
    }

    /**
     * 执行用户指标计算任务（自定义配置）
     *
     * @param userTablaScanBeginSeconds 用户表扫描区间开始时间（秒）
     * @param userTablaScanEndSeconds 用户表扫描区间结束时间（秒）
     * @param userScanPageSize 用户表分页每次扫描大小
     * @param calculateRangeSeconds 埋点表统计时间范围（秒）
     */
    public void executeWithParams(Integer userTablaScanBeginSeconds, Integer userTablaScanEndSeconds,
                                 Integer userScanPageSize, Integer calculateRangeSeconds)
    {
        UserMetricsCalculationConfig config = new UserMetricsCalculationConfig(
            userTablaScanBeginSeconds, userTablaScanEndSeconds, userScanPageSize, calculateRangeSeconds);
        log.info("UserMetricsCalculationTask.executeWithParams# 触发用户指标计算任务，自定义参数：beginSeconds={}, endSeconds={}, pageSize={}, rangeSeconds={}",
                userTablaScanBeginSeconds, userTablaScanEndSeconds, userScanPageSize, calculateRangeSeconds);
        executeWithConfig(config);
    }

    /**
     * 执行用户指标计算任务（配置对象）
     *
     * @param config 计算配置
     */
    private void executeWithConfig(UserMetricsCalculationConfig config)
    {
        long startTime = System.currentTimeMillis();
        try {
            log.info("UserMetricsCalculationTask.executeWithConfig# 开始执行用户指标计算定时任务，config={}", config);
            userMetricsCalculationService.executeUserMetricsCalculation(config);
            long endTime = System.currentTimeMillis();
            log.info("UserMetricsCalculationTask.executeWithConfig# 用户指标计算定时任务执行完成，耗时: {} ms", (endTime - startTime));
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            log.error("UserMetricsCalculationTask.executeWithConfig# 用户指标计算定时任务执行失败，耗时: {} ms", (endTime - startTime), e);
        }
    }
}
