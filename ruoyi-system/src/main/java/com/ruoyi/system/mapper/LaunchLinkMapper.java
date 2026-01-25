package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.LaunchLink;

/**
 * 投放链接Mapper接口
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
public interface LaunchLinkMapper
{
    /**
     * 查询投放链接
     * 
     * @param id 主键ID
     * @return 投放链接信息
     */
    LaunchLink selectLaunchLinkById(Long id);

    /**
     * 查询投放链接列表
     *
     * @param launchLink 查询条件
     * @return 投放链接集合
     */
    List<LaunchLink> selectLaunchLinkList(LaunchLink launchLink);

    /**
     * 新增投放链接
     * 
     * @param launchLink 投放链接
     * @return 结果
     */
    int insertLaunchLink(LaunchLink launchLink);

    /**
     * 修改投放链接
     * 
     * @param launchLink 投放链接
     * @return 结果
     */
    int updateLaunchLink(LaunchLink launchLink);

    /**
     * 删除投放链接（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteLaunchLinkById(Long id);

    /**
     * 批量删除投放链接（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteLaunchLinkByIds(Long[] ids);

    /**
     * 根据 linkId 查询投放链接（精确匹配）
     *
     * @param linkId 链接ID
     * @return LaunchLink 或 null
     */
    LaunchLink selectLaunchLinkByLinkId(String linkId);
    
    /**
     * 批量根据 linkId 列表查询 LaunchLink（用于缓存批量加载）
     *
     * @param linkIds 链接ID 列表
     * @return LaunchLink 列表
     */
    java.util.List<LaunchLink> selectLaunchLinkByLinkIds(java.util.List<String> linkIds);
}


