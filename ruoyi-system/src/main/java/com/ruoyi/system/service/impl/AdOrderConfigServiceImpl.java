package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.cache.AdSlotOrderCache;
import com.ruoyi.system.cache.AdStrategyCache;
import com.ruoyi.system.cache.QuickAppCache;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.dto.DeliveryParamsInfo;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.service.IAdOrderConfigService;
import com.ruoyi.system.strategy.AdMatchEngine;
import com.ruoyi.system.strategy.MatchContext;

/**
 * 广告顺序配置 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class AdOrderConfigServiceImpl implements IAdOrderConfigService
{
    private static final Logger log = LoggerFactory.getLogger(AdOrderConfigServiceImpl.class);

    @Autowired
    private AdOrderConfigMapper adOrderConfigMapper;

    @Autowired
    private AdLevelMapper adLevelMapper;

    @Autowired
    private AdSlotOrderCache adSlotOrderCache;

    @Autowired
    private QuickAppCache quickAppCache;

    @Autowired
    private AdStrategyCache adStrategyCache;

    @Autowired
    private AdMatchEngine adMatchEngine;

    /**
     * 查询广告顺序配置
     * 
     * @param id 主键ID
     * @return 广告顺序配置信息
     */
    @Override
    public AdOrderConfig selectAdOrderConfigById(Long id)
    {
        return adOrderConfigMapper.selectAdOrderConfigById(id);
    }

    /**
     * 查询广告顺序配置列表
     *
     * @param adOrderConfig 广告顺序配置信息
     * @return 广告顺序配置集合
     */
    @Override
    public List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig)
    {
        return adOrderConfigMapper.selectAdOrderConfigList(adOrderConfig);
    }

    /**
     * 查询ID最小的有效广告顺序配置（用于开放接口）
     *
     * @return 广告顺序配置信息，如果不存在返回null
     */
    @Override
    public AdOrderConfig selectMinIdConfig()
    {
        return adOrderConfigMapper.selectMinIdConfig();
    }

    /**
     * 查询前3个ID最小的有效广告顺序配置（用于开放接口兜底逻辑）
     *
     * @return 广告顺序配置集合，最多返回3条记录
     */
    @Override
    public List<AdOrderConfig> selectTop3MinIdConfigs()
    {
        return adOrderConfigMapper.selectTop3MinIdConfigs();
    }

    /**
     * 新增广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置信息
     * @return 结果
     */
    @Override
    public int insertAdOrderConfig(AdOrderConfig adOrderConfig)
    {
        return adOrderConfigMapper.insertAdOrderConfig(adOrderConfig);
    }

    /**
     * 修改广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置信息
     * @return 结果
     */
    @Override
    public int updateAdOrderConfig(AdOrderConfig adOrderConfig)
    {
        return adOrderConfigMapper.updateAdOrderConfig(adOrderConfig);
    }

    /**
     * 批量删除广告顺序配置（软删除）
     * 同时级联删除该配置下的所有层级（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    @Override
    public int deleteAdOrderConfigByIds(Long[] ids)
    {
        // 先级联删除所有层级
        for (Long id : ids)
        {
            adLevelMapper.deleteAdLevelByConfigId(id);
        }
        // 再删除配置
        return adOrderConfigMapper.deleteAdOrderConfigByIds(ids);
    }

    /**
     * 删除广告顺序配置信息（软删除）
     * 同时级联删除该配置下的所有层级（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    @Override
    public int deleteAdOrderConfigById(Long id)
    {
        // 先级联删除所有层级
        adLevelMapper.deleteAdLevelByConfigId(id);
        // 再删除配置
        return adOrderConfigMapper.deleteAdOrderConfigById(id);
    }

    /**
     * C端查询广告顺序集成信息（带本地缓存）
     *
     * @return 已排好序的广告位配置顺序列表（可能为空列表，但不为null）
     */
    @Override
    public List<AdSlotOrderVO> getClientAdSlotOrderList()
    {
        // 原有逻辑已废弃，直接返回空列表
        log.warn("AdOrderConfigServiceImpl.getClientAdSlotOrderList# 该方法已废弃，请使用 getClientAdSlotOrderListByStrategy");
        return new ArrayList<>();
    }

    /**
     * C端查询广告顺序集成信息（基于快应用包名与匹配策略命中目标配置）
     *
     * @param appBundle 快应用包名
     * @param deliveryParams 投放参数
     * @return 已排好序的广告位配置顺序列表（可能为空列表，但不为null）
     */
    @Override
    public List<AdSlotOrderVO> getClientAdSlotOrderListByStrategy(String appBundle, DeliveryParamsInfo deliveryParams)
    {
        try
        {
            // 1. 根据包名获取快应用信息
            QuickAppCache.QuickAppCacheModel quickApp = quickAppCache.getByBundleFromLCache(appBundle);
            if (quickApp == null)
            {
                log.error("AdOrderConfigServiceImpl.getClientAdSlotOrderListByStrategy# 未找到快应用信息 appBundle={}", appBundle);
                return new ArrayList<>();
            }

            Long appId = quickApp.getAppId();

            // 2. 获取该应用下的匹配策略列表
            List<AdStrategyCache.AdStrategyCacheModel> strategies = adStrategyCache.getListByAppIdFromLCache(appId);
            if (strategies == null || strategies.isEmpty())
            {
                log.error("AdOrderConfigServiceImpl.getClientAdSlotOrderListByStrategy# 该应用下未配置有效的匹配策略 appId={}", appId);
                return new ArrayList<>();
            }

            // 3. 构建匹配上下文并命中目标配置ID
            MatchContext context = MatchContext.fromDeliveryParams(deliveryParams);
            Long configId = adMatchEngine.matchConfigId(context, strategies);
            if (configId == null)
            {
                log.error("AdOrderConfigServiceImpl.getClientAdSlotOrderListByStrategy# 策略匹配后未命中任何配置ID appId={}", appId);
                return new ArrayList<>();
            }

            // 4. 根据配置ID获取广告位顺序列表
            return adSlotOrderCache.getByConfigIdFromLCache(configId);
        }
        catch (Exception e)
        {
            log.error("AdOrderConfigServiceImpl.getClientAdSlotOrderListByStrategy# 异常 appBundle={} msg={}", appBundle, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}

