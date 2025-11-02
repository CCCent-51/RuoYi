package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.domain.MaterialConfig;
import com.ruoyi.system.domain.MaterialConfigRelation;
import com.ruoyi.system.mapper.MaterialConfigMapper;
import com.ruoyi.system.mapper.MaterialConfigRelationMapper;
import com.ruoyi.system.service.IMaterialConfigService;

/**
 * 素材配置 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MaterialConfigServiceImpl implements IMaterialConfigService
{
    @Autowired
    private MaterialConfigMapper materialConfigMapper;

    @Autowired
    private MaterialConfigRelationMapper materialConfigRelationMapper;

    /**
     * 查询素材配置
     * 
     * @param configId 配置ID
     * @return 素材配置信息（包含关联的素材列表）
     */
    @Override
    public MaterialConfig selectMaterialConfigByConfigId(Integer configId)
    {
        MaterialConfig config = materialConfigMapper.selectMaterialConfigByConfigId(configId);
        if (config != null)
        {
            // 查询背景图片关联
            @SuppressWarnings("unused")
            List<MaterialConfigRelation> backgroundRelations = 
                materialConfigRelationMapper.selectMaterialConfigRelationByConfigIdAndType(configId, "0");
            // 查询弹窗图片关联
            @SuppressWarnings("unused")
            List<MaterialConfigRelation> popupRelations = 
                materialConfigRelationMapper.selectMaterialConfigRelationByConfigIdAndType(configId, "1");
            
            // 注意：这里可以创建DTO或VO来包含关联的素材列表
            // 由于MaterialConfig实体类中没有关联素材列表的属性，这里只是查询了关联关系
            // 如果需要返回关联的素材信息，建议创建MaterialConfigVO类
        }
        return config;
    }

    /**
     * 查询素材配置列表
     * 
     * @param materialConfig 素材配置信息
     * @return 素材配置集合
     */
    @Override
    public List<MaterialConfig> selectMaterialConfigList(MaterialConfig materialConfig)
    {
        return materialConfigMapper.selectMaterialConfigList(materialConfig);
    }

    /**
     * 新增素材配置（包含关联关系）
     * 
     * @param materialConfig 素材配置信息
     * @param backgroundMaterialIds 背景图片素材ID数组
     * @param popupMaterialIds 弹窗图片素材ID数组
     * @return 结果
     */
    @Transactional
    @Override
    public int insertMaterialConfig(MaterialConfig materialConfig, Integer[] backgroundMaterialIds, Integer[] popupMaterialIds)
    {
        // 1. 保存配置基本信息
        int result = materialConfigMapper.insertMaterialConfig(materialConfig);
        
        // 2. 保存背景图片关联关系
        if (backgroundMaterialIds != null && backgroundMaterialIds.length > 0)
        {
            List<MaterialConfigRelation> backgroundRelations = new ArrayList<>();
            for (int i = 0; i < backgroundMaterialIds.length; i++)
            {
                MaterialConfigRelation relation = new MaterialConfigRelation();
                relation.setConfigId(materialConfig.getConfigId());
                relation.setMaterialId(backgroundMaterialIds[i]);
                relation.setRelationType("0"); // 0=背景
                relation.setSortOrder(i + 1);
                relation.setCreateBy(materialConfig.getCreateBy());
                relation.setCreateTime(new Date());
                backgroundRelations.add(relation);
            }
            if (!backgroundRelations.isEmpty())
            {
                materialConfigRelationMapper.batchInsertMaterialConfigRelation(backgroundRelations);
            }
        }
        
        // 3. 保存弹窗图片关联关系
        if (popupMaterialIds != null && popupMaterialIds.length > 0)
        {
            List<MaterialConfigRelation> popupRelations = new ArrayList<>();
            for (int i = 0; i < popupMaterialIds.length; i++)
            {
                MaterialConfigRelation relation = new MaterialConfigRelation();
                relation.setConfigId(materialConfig.getConfigId());
                relation.setMaterialId(popupMaterialIds[i]);
                relation.setRelationType("1"); // 1=弹窗
                relation.setSortOrder(i + 1);
                relation.setCreateBy(materialConfig.getCreateBy());
                relation.setCreateTime(new Date());
                popupRelations.add(relation);
            }
            if (!popupRelations.isEmpty())
            {
                materialConfigRelationMapper.batchInsertMaterialConfigRelation(popupRelations);
            }
        }
        
        return result;
    }

    /**
     * 修改素材配置（包含关联关系）
     * 
     * @param materialConfig 素材配置信息
     * @param backgroundMaterialIds 背景图片素材ID数组
     * @param popupMaterialIds 弹窗图片素材ID数组
     * @return 结果
     */
    @Transactional
    @Override
    public int updateMaterialConfig(MaterialConfig materialConfig, Integer[] backgroundMaterialIds, Integer[] popupMaterialIds)
    {
        // 1. 更新配置基本信息
        int result = materialConfigMapper.updateMaterialConfig(materialConfig);
        
        // 2. 删除旧的背景图片关联关系
        materialConfigRelationMapper.deleteMaterialConfigRelationByConfigIdAndType(materialConfig.getConfigId(), "0");
        
        // 3. 插入新的背景图片关联关系
        if (backgroundMaterialIds != null && backgroundMaterialIds.length > 0)
        {
            List<MaterialConfigRelation> backgroundRelations = new ArrayList<>();
            for (int i = 0; i < backgroundMaterialIds.length; i++)
            {
                MaterialConfigRelation relation = new MaterialConfigRelation();
                relation.setConfigId(materialConfig.getConfigId());
                relation.setMaterialId(backgroundMaterialIds[i]);
                relation.setRelationType("0"); // 0=背景
                relation.setSortOrder(i + 1);
                relation.setCreateBy(materialConfig.getUpdateBy() != null ? materialConfig.getUpdateBy() : materialConfig.getCreateBy());
                relation.setCreateTime(new Date());
                backgroundRelations.add(relation);
            }
            if (!backgroundRelations.isEmpty())
            {
                materialConfigRelationMapper.batchInsertMaterialConfigRelation(backgroundRelations);
            }
        }
        
        // 4. 删除旧的弹窗图片关联关系
        materialConfigRelationMapper.deleteMaterialConfigRelationByConfigIdAndType(materialConfig.getConfigId(), "1");
        
        // 5. 插入新的弹窗图片关联关系
        if (popupMaterialIds != null && popupMaterialIds.length > 0)
        {
            List<MaterialConfigRelation> popupRelations = new ArrayList<>();
            for (int i = 0; i < popupMaterialIds.length; i++)
            {
                MaterialConfigRelation relation = new MaterialConfigRelation();
                relation.setConfigId(materialConfig.getConfigId());
                relation.setMaterialId(popupMaterialIds[i]);
                relation.setRelationType("1"); // 1=弹窗
                relation.setSortOrder(i + 1);
                relation.setCreateBy(materialConfig.getUpdateBy() != null ? materialConfig.getUpdateBy() : materialConfig.getCreateBy());
                relation.setCreateTime(new Date());
                popupRelations.add(relation);
            }
            if (!popupRelations.isEmpty())
            {
                materialConfigRelationMapper.batchInsertMaterialConfigRelation(popupRelations);
            }
        }
        
        return result;
    }

    /**
     * 批量删除素材配置
     * 
     * @param configIds 需要删除的配置ID
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteMaterialConfigByConfigIds(Integer[] configIds)
    {
        // 批量删除关联关系
        for (Integer configId : configIds)
        {
            materialConfigRelationMapper.deleteMaterialConfigRelationByConfigId(configId);
        }
        // 删除配置（软删除）
        return materialConfigMapper.deleteMaterialConfigByConfigIds(configIds);
    }

    /**
     * 删除素材配置信息
     * 
     * @param configId 配置ID
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteMaterialConfigByConfigId(Integer configId)
    {
        // 级联删除关联关系
        materialConfigRelationMapper.deleteMaterialConfigRelationByConfigId(configId);
        // 删除配置（软删除）
        return materialConfigMapper.deleteMaterialConfigByConfigId(configId);
    }
}

