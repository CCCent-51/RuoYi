package com.ruoyi.system.service;

import com.ruoyi.system.domain.UserMetricsCalculationConfig;

/**
 * 用户指标计算服务接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface IUserMetricsCalculationService
{
    /**
     * 执行用户指标计算任务
     *
     * @param config 计算配置
     */
    public void executeUserMetricsCalculation(UserMetricsCalculationConfig config);
}
