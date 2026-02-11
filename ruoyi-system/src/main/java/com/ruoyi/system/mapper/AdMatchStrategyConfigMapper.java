package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.AdMatchStrategyConfig;

/**
 * 广告位匹配策略Mapper接口
 * 
 * @author ruoyi
 * @date 2026-02-11
 */
public interface AdMatchStrategyConfigMapper
{
    /**
     * 查询广告位匹配策略
     * 
     * @param strategyId 策略ID
     * @return 广告位匹配策略
     */
    AdMatchStrategyConfig selectAdMatchStrategyConfigByStrategyId(Long strategyId);

    /**
     * 查询广告位匹配策略列表
     * 
     * @param adMatchStrategyConfig 查询条件
     * @return 广告位匹配策略集合
     */
    List<AdMatchStrategyConfig> selectAdMatchStrategyConfigList(AdMatchStrategyConfig adMatchStrategyConfig);

    /**
     * 新增广告位匹配策略
     * 
     * @param adMatchStrategyConfig 广告位匹配策略
     * @return 结果
     */
    int insertAdMatchStrategyConfig(AdMatchStrategyConfig adMatchStrategyConfig);

    /**
     * 修改广告位匹配策略
     * 
     * @param adMatchStrategyConfig 广告位匹配策略
     * @return 结果
     */
    int updateAdMatchStrategyConfig(AdMatchStrategyConfig adMatchStrategyConfig);

    /**
     * 删除广告位匹配策略（软删除）
     * 
     * @param strategyId 策略ID
     * @return 结果
     */
    int deleteAdMatchStrategyConfigByStrategyId(Long strategyId);

    /**
     * 批量删除广告位匹配策略（软删除）
     * 
     * @param strategyIds 需要删除的策略ID数组
     * @return 结果
     */
    int deleteAdMatchStrategyConfigByStrategyIds(Long[] strategyIds);

    /**
     * 校验同一快应用下序号是否已存在（有效记录）
     * 
     * @param appId 快应用ID
     * @param sequence 序号
     * @param excludeStrategyId 排除的策略ID（更新时使用）
     * @return 数量
     */
    int countSequenceExists(@Param("appId") Long appId, @Param("sequence") Integer sequence, @Param("excludeStrategyId") Long excludeStrategyId);

    /**
     * C端策略匹配专用：按 appId 分页查询有效记录，按 sequence 升序
     *
     * @param appId 快应用ID
     * @param offset 偏移量
     * @param limit  分页大小
     * @return 策略列表
     */
    List<AdMatchStrategyConfig> selectValidByAppIdOrderBySequencePage(@Param("appId") Long appId, @Param("offset") Integer offset, @Param("limit") Integer limit);
}
