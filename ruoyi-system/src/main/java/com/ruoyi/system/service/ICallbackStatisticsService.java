package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.CallbackStatistics;

/**
 * 回传统计表服务接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface ICallbackStatisticsService
{
    /**
     * 查询回传统计表
     *
     * @param id 回传统计表主键
     * @return 回传统计表
     */
    public CallbackStatistics selectCallbackStatisticsById(Long id);

    /**
     * 查询回传统计表列表
     *
     * @param callbackStatistics 回传统计表
     * @return 回传统计表集合
     */
    public List<CallbackStatistics> selectCallbackStatisticsList(CallbackStatistics callbackStatistics);

    /**
     * 新增回传统计表
     *
     * @param callbackStatistics 回传统计表
     * @return 结果
     */
    public int insertCallbackStatistics(CallbackStatistics callbackStatistics);

    /**
     * 修改回传统计表
     *
     * @param callbackStatistics 回传统计表
     * @return 结果
     */
    public int updateCallbackStatistics(CallbackStatistics callbackStatistics);

    /**
     * 批量删除回传统计表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCallbackStatisticsByIds(Long[] ids);

    /**
     * 删除回传统计表信息
     *
     * @param id 回传统计表主键
     * @return 结果
     */
    public int deleteCallbackStatisticsById(Long id);
}
