package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.domain.MaterialConfig;
import com.ruoyi.system.domain.MaterialConfigRelation;
import com.ruoyi.system.domain.MaterialPool;
import com.ruoyi.system.domain.vo.MaterialConfigVO;
import com.ruoyi.system.mapper.MaterialConfigMapper;
import com.ruoyi.system.mapper.MaterialConfigRelationMapper;
import com.ruoyi.system.mapper.MaterialPoolMapper;
import com.ruoyi.system.service.IMaterialConfigService;
import com.ruoyi.common.utils.StringUtils;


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

    @Autowired
    private MaterialPoolMapper materialPoolMapper;

    /**
     * 查询素材配置
     * 
     * @param configId 配置ID
     * @return 素材配置信息（包含关联的素材列表）
     */
    @Override
    public MaterialConfigVO selectMaterialConfigByConfigId(Integer configId)
    {
        MaterialConfig config = materialConfigMapper.selectMaterialConfigByConfigId(configId);
        if (config == null)
        {
            return null;
        }
        
        // 创建VO对象
        MaterialConfigVO configVO = new MaterialConfigVO(config);
        
        // 查询背景图片关联关系，并按排序顺序排序
        List<MaterialConfigRelation> backgroundRelations = 
            materialConfigRelationMapper.selectMaterialConfigRelationByConfigIdAndType(configId, "0");
        
        // 查询弹窗图片关联关系，并按排序顺序排序
        List<MaterialConfigRelation> popupRelations = 
            materialConfigRelationMapper.selectMaterialConfigRelationByConfigIdAndType(configId, "1");
        
        // 查询背景图片素材信息
        List<MaterialPool> backgroundMaterials = new ArrayList<>();
        if (backgroundRelations != null && !backgroundRelations.isEmpty())
        {
            // 按排序顺序排序
            backgroundRelations.sort(Comparator.comparing(MaterialConfigRelation::getSortOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
            
            // 根据关联关系查询素材详情
            for (MaterialConfigRelation relation : backgroundRelations)
            {
                MaterialPool material = materialPoolMapper.selectMaterialPoolByMaterialId(relation.getMaterialId());
                if (material != null)
                {
                    backgroundMaterials.add(material);
                }
            }
        }
        configVO.setBackgroundMaterials(backgroundMaterials);
        
        // 查询弹窗图片素材信息
        List<MaterialPool> popupMaterials = new ArrayList<>();
        if (popupRelations != null && !popupRelations.isEmpty())
        {
            // 按排序顺序排序
            popupRelations.sort(Comparator.comparing(MaterialConfigRelation::getSortOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
            
            // 根据关联关系查询素材详情
            for (MaterialConfigRelation relation : popupRelations)
            {
                MaterialPool material = materialPoolMapper.selectMaterialPoolByMaterialId(relation.getMaterialId());
                if (material != null)
                {
                    popupMaterials.add(material);
                }
            }
        }
        configVO.setPopupMaterials(popupMaterials);
        
        return configVO;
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

    /**
     * 根据包名和厂商查询素材配置（用于开放接口）
     *
     * @param appBundle 快应用包名
     * @param manufacturer 厂商编码（如1代表荣耀、2代表VIVO等）
     * @return 素材配置信息（包含关联的素材列表）
     */
    @Override
    public MaterialConfigVO selectMaterialConfigForOpenApi(String appBundle, Integer manufacturer)
    {
        MaterialConfig config = null;

        // 如果两个参数都为空，直接查询ID最小的一条配置
        if (StringUtils.isEmpty(appBundle) && manufacturer == null)
        {
            config = materialConfigMapper.selectMaterialConfigForOpenApi(null, null);
        }
        else
        {
            // 否则先尝试根据参数查询
            config = materialConfigMapper.selectMaterialConfigForOpenApi(appBundle, manufacturer);

            // 如果没找到匹配的配置，则兜底查询ID最小的一条配置
            if (config == null)
            {
                config = materialConfigMapper.selectMaterialConfigForOpenApi(null, null);
            }
        }

        // 如果还是没找到，返回null
        if (config == null)
        {
            return null;
        }

        // 转换为VO对象，包含关联的素材信息
        return selectMaterialConfigByConfigId(config.getConfigId());
    }
}

