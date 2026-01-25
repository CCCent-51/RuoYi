package com.ruoyi.system.service.impl;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.mapper.CallbackStatisticsMapper;
import com.ruoyi.system.domain.CallbackStatistics;
import com.ruoyi.system.service.ICallbackStatisticsService;

/**
 * 回传统计表服务实现
 *
 * @author ruoyi
 * @date 2025-01-18
 */
@Service
public class CallbackStatisticsServiceImpl implements ICallbackStatisticsService
{
    private static final Logger logger = LoggerFactory.getLogger(CallbackStatisticsServiceImpl.class);
    @Autowired
    private CallbackStatisticsMapper callbackStatisticsMapper;

    /**
     * 查询回传统计表
     *
     * @param id 回传统计表主键
     * @return 回传统计表
     */
    @Override
    public CallbackStatistics selectCallbackStatisticsById(Long id)
    {
        return callbackStatisticsMapper.selectCallbackStatisticsById(id);
    }

    /**
     * 查询回传统计表列表
     *
     * @param callbackStatistics 回传统计表
     * @return 回传统计表
     */
    @Override
    public List<CallbackStatistics> selectCallbackStatisticsList(CallbackStatistics callbackStatistics)
    {
        return callbackStatisticsMapper.selectCallbackStatisticsList(callbackStatistics);
    }

    /**
     * 新增回传统计表
     *
     * @param callbackStatistics 回传统计表
     * @return 结果
     */
    @Override
    public int insertCallbackStatistics(CallbackStatistics callbackStatistics)
    {
        // 生成dimension_key：ua_link_id和ua_group_id用下划线拼接
        generateAndSetDimensionKey(callbackStatistics);
        return callbackStatisticsMapper.insertCallbackStatistics(callbackStatistics);
    }

    @Override
    public int updateTotalEcpmFenByDimension(String dimensionKey, Integer callbackDate, Integer addFen, Integer updateTimeUnix)
    {
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("dimensionKey", dimensionKey);
        params.put("callbackDate", callbackDate);
        params.put("addFen", addFen);
        params.put("updateTimeUnix", updateTimeUnix);
        return callbackStatisticsMapper.updateTotalEcpmFenByDimension(params);
    }

    @Override
    public int invalidateByLinkIdAndDate(String linkId, Integer callbackDate, Integer updateTimeUnix)
    {
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("linkId", linkId);
        params.put("callbackDate", callbackDate);
        params.put("updateTimeUnix", updateTimeUnix);
        return callbackStatisticsMapper.invalidateByLinkIdAndDate(params);
    }

    @Override
    public int invalidateByLinkIdsForDate(java.util.List<String> linkIds, Integer callbackDate, Integer updateTimeUnix)
    {
        if (linkIds == null || linkIds.isEmpty())
        {
            return 0;
        }
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("linkIds", linkIds);
        params.put("callbackDate", callbackDate);
        params.put("updateTimeUnix", updateTimeUnix);
        try
        {
            return callbackStatisticsMapper.invalidateByLinkIds(params);
        }
        catch (Exception e)
        {
            logger.error("invalidateByLinkIdsForDate# 批量重置统计表sql执行出错 msg={}， params：{}", e.getMessage(), params, e);
            // fallback to single updates
            int total = 0;
            for (String linkId : linkIds)
            {
                if (linkId == null) continue;
                try
                {
                    total += invalidateByLinkIdAndDate(linkId, callbackDate, updateTimeUnix);
                }
                catch (Exception ex)
                {
                    logger.error("invalidateByLinkIdsForDate# 重置统计表sql执行出错 linkId={} err={}", linkId, ex.getMessage(), e);
                }
            }
            return total;
        }
    }

    @Override
    public int invalidateByLinkIdsToday(java.util.List<String> linkIds)
    {
        if (linkIds == null || linkIds.isEmpty())
        {
            return 0;
        }
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.systemDefault());
        int callbackDate = Integer.parseInt(today.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE));
        int nowSeconds = (int)(System.currentTimeMillis() / 1000L);
        return invalidateByLinkIdsForDate(linkIds, callbackDate, nowSeconds);
    }

    /**
     * 修改回传统计表
     *
     * @param callbackStatistics 回传统计表
     * @return 结果
     */
    @Override
    public int updateCallbackStatistics(CallbackStatistics callbackStatistics)
    {
        return callbackStatisticsMapper.updateCallbackStatistics(callbackStatistics);
    }

    /**
     * 批量删除回传统计表
     *
     * @param ids 需要删除的回传统计表主键
     * @return 结果
     */
    @Override
    public int deleteCallbackStatisticsByIds(Long[] ids)
    {
        return callbackStatisticsMapper.deleteCallbackStatisticsByIds(ids);
    }

    /**
     * 删除回传统计表信息
     *
     * @param id 回传统计表主键
     * @return 结果
     */
    @Override
    public int deleteCallbackStatisticsById(Long id)
    {
        return callbackStatisticsMapper.deleteCallbackStatisticsById(id);
    }

    /**
     * 生成并设置维度key
     *
     * @param callbackStatistics 回传统计对象
     */
    private void generateAndSetDimensionKey(CallbackStatistics callbackStatistics) {
        String dimensionKey = GenerateKeyUtils.generateDimensionKey(callbackStatistics.getUaLinkId(), callbackStatistics.getUaGroupId());
        callbackStatistics.setDimensionKey(dimensionKey);
    }

}
