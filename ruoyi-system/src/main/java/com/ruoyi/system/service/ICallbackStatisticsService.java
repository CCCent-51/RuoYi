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
     * 增加 totalEcpmFen（分）并更新 updateTimeUnix，基于 dimensionKey + callbackDate
     *
     * @param dimensionKey 维度key
     * @param callbackDate 回传日期（yyyyMMdd）
     * @param addFen 增量 ecpm（分）
     * @param updateTimeUnix 更新时间（秒）
     * @return 更新行数
     */
    public int updateTotalEcpmFenByDimension(String dimensionKey, Integer callbackDate, Integer addFen, Integer updateTimeUnix);

    /**
     * 将指定 linkId 在当天的 callback_statistics 置为无效（valid = NULL），并更新 updateTimeUnix
     *
     * @param linkId 链接id
     * @param callbackDate 回传日期
     * @param updateTimeUnix 更新时间（秒）
     * @return 更新行数
     */
    public int invalidateByLinkIdAndDate(String linkId, Integer callbackDate, Integer updateTimeUnix);

    /**
     * 批量将指定 linkId 列表在给定日期的 callback_statistics 置为无效（valid = NULL），并更新 updateTimeUnix
     *
     * @param linkIds 链接id 列表
     * @param callbackDate 回传日期（yyyyMMdd）
     * @param updateTimeUnix 更新时间（秒）
     * @return 更新总行数
     */
    public int invalidateByLinkIdsForDate(java.util.List<String> linkIds, Integer callbackDate, Integer updateTimeUnix);
    
    /**
     * 批量将指定 link_id 列表在当天的 callback_statistics 置为无效（valid = NULL）。
     * 方法内部自动计算 callbackDate（今天）和 updateTimeUnix（当前秒级时间）并执行批量更新。
     *
     * @param linkIds 链接id 列表
     * @return 更新总行数
     */
    public int invalidateByLinkIdsToday(java.util.List<String> linkIds);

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
