package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.CallbackStatistics;

/**
 * 回传统计表Mapper接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface CallbackStatisticsMapper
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
     * 删除回传统计表
     *
     * @param id 回传统计表主键
     * @return 结果
     */
    public int deleteCallbackStatisticsById(Long id);

    /**
     * 批量删除回传统计表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCallbackStatisticsByIds(Long[] ids);

    /**
     * 分页查询需要回传的统计记录
     *
     * @param callbackDate 回传日期
     * @param lastId 最后查询的ID，用于分页
     * @param pageSize 分页大小
     * @return 回传统计表集合
     */
    public List<CallbackStatistics> selectCallbackStatisticsForCallback(@Param("callbackDate") Integer callbackDate,
                                                                        @Param("lastId") Long lastId,
                                                                        @Param("pageSize") Integer pageSize);

    /**
     * 更新回传统计信息
     *
     * @param callbackStatistics 回传统计表
     * @return 结果
     */
    public int updateCallbackStatisticsForCallback(CallbackStatistics callbackStatistics);

    /**
     * 增加 total_ecpm_fen 并更新 update_time_unix，基于 dimension_key + callback_date + valid = 1
     *
     * @param params 包含 dimensionKey (String), callbackDate (Integer), addFen (Integer), updateTimeUnix (Integer)
     * @return 更新行数
     */
    public int updateTotalEcpmFenByDimension(java.util.Map<String, Object> params);

    /**
     * 将指定 linkId 在当天的 callback_statistics 置为无效（valid = NULL），并更新 update_time_unix
     *
     * @param params 包含 linkId (String), callbackDate (Integer), updateTimeUnix (Integer)
     * @return 更新行数
     */
    public int invalidateByLinkIdAndDate(java.util.Map<String, Object> params);
    
    /**
     * 批量将指定 link_id 列表在当天的 callback_statistics 置为无效（valid = NULL），并更新 update_time_unix
     *
     * @param params 包含 linkIds (List<String>), callbackDate (Integer), updateTimeUnix (Integer)
     * @return 更新行数
     */
    public int invalidateByLinkIds(java.util.Map<String, Object> params);
}
