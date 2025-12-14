package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.AdLevel;

/**
 * 广告层级Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface AdLevelMapper
{
    /**
     * 查询广告层级
     * 
     * @param id 主键ID
     * @return 广告层级信息
     */
    AdLevel selectAdLevelById(Long id);

    /**
     * 查询广告层级列表（根据配置ID）
     * 
     * @param configId 配置ID
     * @return 广告层级集合（按层级升序排列）
     */
    List<AdLevel> selectAdLevelListByConfigId(Long configId);

    /**
     * 查询广告层级列表（带查询条件）
     * 
     * @param adLevel 广告层级查询条件
     * @return 广告层级集合
     */
    List<AdLevel> selectAdLevelList(AdLevel adLevel);

    /**
     * 检查层级是否已存在（用于唯一性验证）
     * 
     * @param configId 配置ID
     * @param levelOrder 层级
     * @param excludeId 排除的主键ID（用于修改时排除自身）
     * @return 如果已存在返回层级信息，否则返回null
     */
    AdLevel selectAdLevelByConfigIdAndLevel(@Param("configId") Long configId, @Param("levelOrder") Integer levelOrder, @Param("excludeId") Long excludeId);

    /**
     * 新增广告层级
     * 
     * @param adLevel 广告层级信息
     * @return 结果
     */
    int insertAdLevel(AdLevel adLevel);

    /**
     * 修改广告层级
     * 
     * @param adLevel 广告层级信息
     * @return 结果
     */
    int updateAdLevel(AdLevel adLevel);

    /**
     * 删除广告层级（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteAdLevelById(Long id);

    /**
     * 批量删除广告层级（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteAdLevelByIds(Long[] ids);

    /**
     * 根据配置ID删除所有层级（软删除）
     * 
     * @param configId 配置ID
     * @return 结果
     */
    int deleteAdLevelByConfigId(Long configId);
}

