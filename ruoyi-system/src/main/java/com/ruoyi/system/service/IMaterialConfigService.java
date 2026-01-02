package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.MaterialConfig;
import com.ruoyi.system.domain.vo.MaterialConfigVO;

/**
 * 素材配置 服务层
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMaterialConfigService
{
    /**
     * 查询素材配置
     * 
     * @param configId 配置ID
     * @return 素材配置信息（包含关联的素材列表）
     */
    public MaterialConfigVO selectMaterialConfigByConfigId(Integer configId);

    /**
     * 查询素材配置列表
     * 
     * @param materialConfig 素材配置信息
     * @return 素材配置集合
     */
    public List<MaterialConfig> selectMaterialConfigList(MaterialConfig materialConfig);

    /**
     * 新增素材配置（包含关联关系）
     * 
     * @param materialConfig 素材配置信息
     * @param backgroundMaterialIds 背景图片素材ID数组
     * @param popupMaterialIds 弹窗图片素材ID数组
     * @return 结果
     */
    public int insertMaterialConfig(MaterialConfig materialConfig, Integer[] backgroundMaterialIds, Integer[] popupMaterialIds);

    /**
     * 修改素材配置（包含关联关系）
     * 
     * @param materialConfig 素材配置信息
     * @param backgroundMaterialIds 背景图片素材ID数组
     * @param popupMaterialIds 弹窗图片素材ID数组
     * @return 结果
     */
    public int updateMaterialConfig(MaterialConfig materialConfig, Integer[] backgroundMaterialIds, Integer[] popupMaterialIds);

    /**
     * 批量删除素材配置
     * 
     * @param configIds 需要删除的配置ID
     * @return 结果
     */
    public int deleteMaterialConfigByConfigIds(Integer[] configIds);

    /**
     * 删除素材配置信息
     *
     * @param configId 配置ID
     * @return 结果
     */
    public int deleteMaterialConfigByConfigId(Integer configId);

    /**
     * 根据包名和厂商查询素材配置（用于开放接口）
     *
     * @param appBundle 快应用包名
     * @param manufacturer 厂商编码（如1代表荣耀、2代表VIVO等）
     * @return 素材配置信息（包含关联的素材列表）
     */
    public MaterialConfigVO selectMaterialConfigForOpenApi(String appBundle, Integer manufacturer);
}

