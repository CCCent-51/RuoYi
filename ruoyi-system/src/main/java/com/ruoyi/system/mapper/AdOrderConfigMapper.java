package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.AdOrderConfig;

/**
 * 广告顺序配置Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface AdOrderConfigMapper
{
    /**
     * 查询广告顺序配置
     * 
     * @param id 主键ID
     * @return 广告顺序配置信息
     */
    AdOrderConfig selectAdOrderConfigById(Long id);

    /**
     * 查询广告顺序配置列表
     *
     * @param adOrderConfig 广告顺序配置查询条件
     * @return 广告顺序配置集合
     */
    List<AdOrderConfig> selectAdOrderConfigList(AdOrderConfig adOrderConfig);

    /**
     * 查询ID最小的有效广告顺序配置（用于开放接口）
     *
     * @return 广告顺序配置信息，如果不存在返回null
     */
    AdOrderConfig selectMinIdConfig();

    /**
     * 查询前3个ID最小的有效广告顺序配置（用于开放接口兜底逻辑）
     *
     * @return 广告顺序配置集合，最多返回3条记录
     */
    List<AdOrderConfig> selectTop3MinIdConfigs();

    /**
     * 新增广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置信息
     * @return 结果
     */
    int insertAdOrderConfig(AdOrderConfig adOrderConfig);

    /**
     * 修改广告顺序配置
     * 
     * @param adOrderConfig 广告顺序配置信息
     * @return 结果
     */
    int updateAdOrderConfig(AdOrderConfig adOrderConfig);

    /**
     * 删除广告顺序配置（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteAdOrderConfigById(Long id);

    /**
     * 批量删除广告顺序配置（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteAdOrderConfigByIds(Long[] ids);
    /**
     * 批量查询广告顺序配置
     * 
     * @param ids ID集合
     * @return 结果
     */
    List<AdOrderConfig> selectAdOrderConfigByIds(@Param("ids") List<Long> ids);
}

