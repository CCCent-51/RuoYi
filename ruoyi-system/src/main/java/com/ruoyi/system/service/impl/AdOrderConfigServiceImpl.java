package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.cache.AdSlotOrderCache;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.vo.AdSlotOrderVO;
import com.ruoyi.system.mapper.AdOrderConfigMapper;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.service.IAdOrderConfigService;

/**
 * 广告顺序配置 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class AdOrderConfigServiceImpl implements IAdOrderConfigService
{
    @Autowired
    private AdOrderConfigMapper adOrderConfigMapper;

    @Autowired
    private AdLevelMapper adLevelMapper;

    @Autowired
    private AdSlotOrderCache adSlotOrderCache;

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
        // 业务逻辑封装在 AdSlotOrderCache 中，服务层只负责调度
        return adSlotOrderCache.getDefault();
    }
}

