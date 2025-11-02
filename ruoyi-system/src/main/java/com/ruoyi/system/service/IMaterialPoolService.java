package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.MaterialPool;

/**
 * 素材池 服务层
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMaterialPoolService
{
    /**
     * 查询素材池
     * 
     * @param materialId 素材ID
     * @return 素材池信息
     */
    public MaterialPool selectMaterialPoolByMaterialId(Integer materialId);

    /**
     * 查询素材池列表
     * 
     * @param materialPool 素材池信息
     * @return 素材池集合
     */
    public List<MaterialPool> selectMaterialPoolList(MaterialPool materialPool);

    /**
     * 新增素材池
     * 
     * @param materialPool 素材池信息
     * @return 结果
     */
    public int insertMaterialPool(MaterialPool materialPool);

    /**
     * 修改素材池
     * 
     * @param materialPool 素材池信息
     * @return 结果
     */
    public int updateMaterialPool(MaterialPool materialPool);

    /**
     * 批量删除素材池
     * 
     * @param materialIds 需要删除的素材ID
     * @return 结果
     */
    public int deleteMaterialPoolByMaterialIds(Integer[] materialIds);

    /**
     * 删除素材池信息
     * 
     * @param materialId 素材ID
     * @return 结果
     */
    public int deleteMaterialPoolByMaterialId(Integer materialId);

    /**
     * 检查标题是否已存在（用于验证唯一性）
     * 
     * @param title 标题
     * @param excludeMaterialId 排除的素材ID（用于更新时排除自身）
     * @return 如果已存在返回true，否则返回false
     */
    public boolean checkTitleExists(String title, Integer excludeMaterialId);
}

