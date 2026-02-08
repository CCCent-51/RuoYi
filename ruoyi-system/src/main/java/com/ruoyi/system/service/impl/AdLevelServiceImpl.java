package com.ruoyi.system.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.AdOrderConfig;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.service.IAdOrderConfigService;
import com.ruoyi.system.service.IAdSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.AdLevel;
import com.ruoyi.system.mapper.AdLevelMapper;
import com.ruoyi.system.service.IAdLevelService;

/**
 * 广告层级 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class AdLevelServiceImpl implements IAdLevelService
{
    @Autowired
    private AdLevelMapper adLevelMapper;

    @Autowired
    private IAdOrderConfigService adOrderConfigService;

    @Autowired
    private IAdSlotService adSlotService;

    /**
     * 查询广告层级
     * 
     * @param id 主键ID
     * @return 广告层级信息
     */
    @Override
    public AdLevel selectAdLevelById(Long id)
    {
        return adLevelMapper.selectAdLevelById(id);
    }

    /**
     * 查询广告层级列表（根据配置ID，按层级升序）
     * 
     * @param configId 配置ID
     * @return 广告层级集合
     */
    @Override
    public List<AdLevel> selectAdLevelListByConfigId(Long configId)
    {
        return adLevelMapper.selectAdLevelListByConfigId(configId);
    }

    /**
     * 查询广告层级列表
     * 
     * @param adLevel 广告层级信息
     * @return 广告层级集合
     */
    @Override
    public List<AdLevel> selectAdLevelList(AdLevel adLevel)
    {
        return adLevelMapper.selectAdLevelList(adLevel);
    }

    /**
     * 新增广告层级
     * 
     * @param adLevel 广告层级信息
     * @return 结果
     */
    @Override
    public int insertAdLevel(AdLevel adLevel)
    {
        Long appId = getAppIdByConfigId(adLevel.getConfigId());
        adLevel.setAppId(appId);
        checkAdSlotAppIdMatch(adLevel.getAdSlotIds(), appId);
        return adLevelMapper.insertAdLevel(adLevel);
    }

    /**
     * 修改广告层级
     * 
     * @param adLevel 广告层级信息
     * @return 结果
     */
    @Override
    public int updateAdLevel(AdLevel adLevel)
    {
        Long appId = getAppIdByConfigId(adLevel.getConfigId());
        adLevel.setAppId(appId);
        checkAdSlotAppIdMatch(adLevel.getAdSlotIds(), appId);
        return adLevelMapper.updateAdLevel(adLevel);
    }

    /**
     * 批量删除广告层级（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    @Override
    public int deleteAdLevelByIds(Long[] ids)
    {
        return adLevelMapper.deleteAdLevelByIds(ids);
    }

    /**
     * 删除广告层级信息（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    @Override
    public int deleteAdLevelById(Long id)
    {
        return adLevelMapper.deleteAdLevelById(id);
    }

    /**
     * 检查层级是否已存在（用于唯一性验证）
     * 
     * @param configId 配置ID
     * @param levelOrder 层级
     * @param excludeId 排除的主键ID（用于修改时排除自身）
     * @return 如果已存在返回true，否则返回false
     */
    @Override
    public boolean checkLevelExists(Long configId, Integer levelOrder, Long excludeId)
    {
        AdLevel existing = adLevelMapper.selectAdLevelByConfigIdAndLevel(configId, levelOrder, excludeId);
        return existing != null;
    }

    private Long getAppIdByConfigId(Long configId)
    {
        if (configId == null)
        {
            throw new ServiceException("配置ID不能为空");
        }
        AdOrderConfig adOrderConfig = adOrderConfigService.selectAdOrderConfigById(configId);
        if (adOrderConfig == null || adOrderConfig.getAppId() == null)
        {
            throw new ServiceException("配置不存在或未绑定快应用ID，configId：" + configId);
        }
        return adOrderConfig.getAppId();
    }

    private void checkAdSlotAppIdMatch(String adSlotIds, Long appId)
    {
        if (appId == null)
        {
            throw new ServiceException("快应用ID不能为空");
        }
        if (adSlotIds == null || adSlotIds.trim().isEmpty())
        {
            throw new ServiceException("广告位ID不能为空");
        }

        List<Long> adSlotIdList = Arrays.stream(adSlotIds.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(Long::valueOf)
            .distinct()
            .collect(Collectors.toList());

        for (Long adSlotId : adSlotIdList)
        {
            AdSlot adSlot = adSlotService.selectAdSlotById(adSlotId);
            if (adSlot == null)
            {
                throw new ServiceException("广告位不存在，adSlotId：" + adSlotId);
            }
            if (!Objects.equals(appId, adSlot.getAppId()))
            {
                throw new ServiceException("广告位ID与快应用ID不匹配，adSlotId：" + adSlotId + "，appId：" + appId);
            }
        }
    }
}

