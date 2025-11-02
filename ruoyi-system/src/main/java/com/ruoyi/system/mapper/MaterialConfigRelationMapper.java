package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.MaterialConfigRelation;

/**
 * 素材配置关联 数据层
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MaterialConfigRelationMapper
{
    /**
     * 查询素材配置关联
     * 
     * @param relationId 关联ID
     * @return 素材配置关联信息
     */
    public MaterialConfigRelation selectMaterialConfigRelationByRelationId(Integer relationId);

    /**
     * 查询素材配置关联列表
     * 
     * @param materialConfigRelation 素材配置关联查询条件
     * @return 素材配置关联集合
     */
    public List<MaterialConfigRelation> selectMaterialConfigRelationList(MaterialConfigRelation materialConfigRelation);

    /**
     * 根据配置ID和关联类型查询关联的素材列表
     * 
     * @param configId 配置ID
     * @param relationType 关联类型（0背景，1弹窗）
     * @return 素材关联列表
     */
    public List<MaterialConfigRelation> selectMaterialConfigRelationByConfigIdAndType(@Param("configId") Integer configId, @Param("relationType") String relationType);

    /**
     * 新增素材配置关联
     * 
     * @param materialConfigRelation 素材配置关联信息
     * @return 结果
     */
    public int insertMaterialConfigRelation(MaterialConfigRelation materialConfigRelation);

    /**
     * 批量新增素材配置关联
     * 
     * @param relationList 关联列表
     * @return 结果
     */
    public int batchInsertMaterialConfigRelation(List<MaterialConfigRelation> relationList);

    /**
     * 修改素材配置关联
     * 
     * @param materialConfigRelation 素材配置关联信息
     * @return 结果
     */
    public int updateMaterialConfigRelation(MaterialConfigRelation materialConfigRelation);

    /**
     * 删除素材配置关联
     * 
     * @param relationId 关联ID
     * @return 结果
     */
    public int deleteMaterialConfigRelationByRelationId(Integer relationId);

    /**
     * 根据配置ID删除关联关系
     * 
     * @param configId 配置ID
     * @return 结果
     */
    public int deleteMaterialConfigRelationByConfigId(Integer configId);

    /**
     * 根据配置ID和关联类型删除关联关系
     * 
     * @param configId 配置ID
     * @param relationType 关联类型
     * @return 结果
     */
    public int deleteMaterialConfigRelationByConfigIdAndType(@Param("configId") Integer configId, @Param("relationType") String relationType);

    /**
     * 批量删除素材配置关联
     * 
     * @param relationIds 需要删除的关联ID
     * @return 结果
     */
    public int deleteMaterialConfigRelationByRelationIds(Integer[] relationIds);

    /**
     * 根据素材ID删除关联关系
     * 
     * @param materialId 素材ID
     * @return 结果
     */
    public int deleteMaterialConfigRelationByMaterialId(Integer materialId);

    /**
     * 根据素材ID批量删除关联关系
     * 
     * @param materialIds 需要删除的素材ID数组
     * @return 结果
     */
    public int deleteMaterialConfigRelationByMaterialIds(Integer[] materialIds);
}

