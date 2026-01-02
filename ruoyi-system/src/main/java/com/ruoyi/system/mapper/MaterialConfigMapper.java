package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.MaterialConfig;
import org.apache.ibatis.annotations.Param;

/**
 * 素材配置 数据层
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MaterialConfigMapper
{
    /**
     * 查询素材配置
     * 
     * @param configId 配置ID
     * @return 素材配置信息
     */
    public MaterialConfig selectMaterialConfigByConfigId(Integer configId);

    /**
     * 查询素材配置列表
     * 
     * @param materialConfig 素材配置信息
     * @return 素材配置集合
     */
    public List<MaterialConfig> selectMaterialConfigList(MaterialConfig materialConfig);

    /**
     * 新增素材配置
     * 
     * @param materialConfig 素材配置信息
     * @return 结果
     */
    public int insertMaterialConfig(MaterialConfig materialConfig);

    /**
     * 修改素材配置
     * 
     * @param materialConfig 素材配置信息
     * @return 结果
     */
    public int updateMaterialConfig(MaterialConfig materialConfig);

    /**
     * 删除素材配置
     * 
     * @param configId 配置ID
     * @return 结果
     */
    public int deleteMaterialConfigByConfigId(Integer configId);

    /**
     * 批量删除素材配置
     *
     * @param configIds 需要删除的配置ID
     * @return 结果
     */
    public int deleteMaterialConfigByConfigIds(Integer[] configIds);

    /**
     * 根据包名和厂商查询素材配置（用于开放接口）
     *
     * @param packageName 包名
     * @param manufacturer 厂商编码（如"1"代表荣耀）
     * @return 素材配置信息
     */
    public MaterialConfig selectMaterialConfigForOpenApi(@Param("packageName") String packageName, @Param("manufacturer") Integer manufacturer);
}

