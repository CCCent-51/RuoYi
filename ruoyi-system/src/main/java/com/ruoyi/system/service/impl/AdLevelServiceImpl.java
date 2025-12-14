package com.ruoyi.system.service.impl;

import java.util.List;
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
}

