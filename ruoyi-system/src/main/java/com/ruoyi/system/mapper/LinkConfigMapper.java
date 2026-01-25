package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.LinkConfig;

/**
 * 链接配置Mapper接口
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
public interface LinkConfigMapper
{
    /**
     * 查询链接配置
     * 
     * @param linkConfigId 主键ID
     * @return 链接配置信息
     */
    LinkConfig selectLinkConfigById(Long linkConfigId);

    /**
     * 查询链接配置列表
     *
     * @param linkConfig 查询条件
     * @return 链接配置集合
     */
    List<LinkConfig> selectLinkConfigList(LinkConfig linkConfig);

    /**
     * 查询ID最小的一条有效链接配置（用于开放接口兜底）
     *
     * @return 链接配置信息，如果不存在返回null
     */
    LinkConfig selectMinIdConfig();

    /**
     * 新增链接配置
     * 
     * @param linkConfig 链接配置信息
     * @return 结果
     */
    int insertLinkConfig(LinkConfig linkConfig);

    /**
     * 修改链接配置
     * 
     * @param linkConfig 链接配置信息
     * @return 结果
     */
    int updateLinkConfig(LinkConfig linkConfig);

    /**
     * 删除链接配置（软删除）
     * 
     * @param linkConfigId 主键ID
     * @return 结果
     */
    int deleteLinkConfigById(Long linkConfigId);

    /**
     * 批量删除链接配置（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteLinkConfigByIds(Long[] ids);

    /**
     * 批量查询 LinkConfig（用于缓存批量加载）
     *
     * @param ids id 列表
     * @return LinkConfig 列表
     */
    java.util.List<LinkConfig> selectLinkConfigByIds(java.util.List<Long> ids);
}


