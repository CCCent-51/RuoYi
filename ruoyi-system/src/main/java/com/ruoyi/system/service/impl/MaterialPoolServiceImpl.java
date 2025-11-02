package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.MaterialPool;
import com.ruoyi.system.domain.MaterialConfigRelation;
import com.ruoyi.system.mapper.MaterialPoolMapper;
import com.ruoyi.system.mapper.MaterialConfigRelationMapper;
import com.ruoyi.system.service.IMaterialPoolService;

/**
 * 素材池 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MaterialPoolServiceImpl implements IMaterialPoolService
{
    @Autowired
    private MaterialPoolMapper materialPoolMapper;

    @Autowired
    private MaterialConfigRelationMapper materialConfigRelationMapper;

    /**
     * 查询素材池
     * 
     * @param materialId 素材ID
     * @return 素材池信息
     */
    @Override
    public MaterialPool selectMaterialPoolByMaterialId(Integer materialId)
    {
        return materialPoolMapper.selectMaterialPoolByMaterialId(materialId);
    }

    /**
     * 查询素材池列表
     * 
     * @param materialPool 素材池信息
     * @return 素材池集合
     */
    @Override
    public List<MaterialPool> selectMaterialPoolList(MaterialPool materialPool)
    {
        return materialPoolMapper.selectMaterialPoolList(materialPool);
    }

    /**
     * 新增素材池
     * 
     * @param materialPool 素材池信息
     * @return 结果
     */
    @Override
    public int insertMaterialPool(MaterialPool materialPool)
    {
        return materialPoolMapper.insertMaterialPool(materialPool);
    }

    /**
     * 修改素材池
     * 
     * @param materialPool 素材池信息
     * @return 结果
     */
    @Override
    public int updateMaterialPool(MaterialPool materialPool)
    {
        return materialPoolMapper.updateMaterialPool(materialPool);
    }

    /**
     * 批量删除素材池
     * 
     * @param materialIds 需要删除的素材ID
     * @return 结果
     */
    @Override
    public int deleteMaterialPoolByMaterialIds(Integer[] materialIds)
    {
        return materialPoolMapper.deleteMaterialPoolByMaterialIds(materialIds);
    }

    /**
     * 删除素材池信息
     * 
     * @param materialId 素材ID
     * @return 结果
     */
    @Override
    public int deleteMaterialPoolByMaterialId(Integer materialId)
    {
        // 删除素材前，检查是否被配置引用
        // 如果被引用，仍然可以软删除（设置del_flag='2'），素材仍然存在于关联关系中
        MaterialConfigRelation queryRelation = new MaterialConfigRelation();
        queryRelation.setMaterialId(materialId);
        List<MaterialConfigRelation> relations = materialConfigRelationMapper.selectMaterialConfigRelationList(queryRelation);
        if (relations != null && !relations.isEmpty()) {
            // 如果被引用，直接软删除（允许删除但素材仍然存在于关联关系中）
            // 这里采用软删除，不阻止删除操作
        }
        return materialPoolMapper.deleteMaterialPoolByMaterialId(materialId);
    }
}

