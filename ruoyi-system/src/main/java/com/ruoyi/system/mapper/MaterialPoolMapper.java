package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.MaterialPool;

/**
 * 素材池 数据层
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MaterialPoolMapper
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
     * 根据标题查询素材池（用于验证标题唯一性）
     * 
     * @param title 标题
     * @return 素材池信息
     */
    public MaterialPool selectMaterialPoolByTitle(String title);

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
     * 删除素材池
     * 
     * @param materialId 素材ID
     * @return 结果
     */
    public int deleteMaterialPoolByMaterialId(Integer materialId);

    /**
     * 批量删除素材池
     * 
     * @param materialIds 需要删除的素材ID
     * @return 结果
     */
    public int deleteMaterialPoolByMaterialIds(Integer[] materialIds);
}

