package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AdMatchStrategyConfig;
import com.ruoyi.system.domain.vo.AdMatchStrategyConfigVO;

/**
 * 广告位匹配策略Service接口
 * 
 * @author ruoyi
 * @date 2026-02-11
 */
public interface IAdMatchStrategyConfigService 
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
     * @param adMatchStrategyConfig 广告位匹配策略
     * @return 广告位匹配策略集合
     */
    List<AdMatchStrategyConfigVO> selectAdMatchStrategyConfigList(AdMatchStrategyConfig adMatchStrategyConfig);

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
     * 批量删除广告位匹配策略
     * 
     * @param strategyIds 需要删除的策略ID数组
     * @return 结果
     */
    int deleteAdMatchStrategyConfigByStrategyIds(Long[] strategyIds);

    /**
     * 删除广告位匹配策略信息
     * 
     * @param strategyId 策略ID
     * @return 结果
     */
    int deleteAdMatchStrategyConfigByStrategyId(Long strategyId);

    /**
     * 校验序号是否唯一
     * 
     * @param adMatchStrategyConfig 策略信息
     * @return 结果
     */
    boolean checkSequenceUnique(AdMatchStrategyConfig adMatchStrategyConfig);
}
