package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.LaunchLink;

/**
 * 投放链接Service接口
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
public interface ILaunchLinkService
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
     * 批量删除投放链接（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteLaunchLinkByIds(Long[] ids);

    /**
     * 删除投放链接信息（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteLaunchLinkById(Long id);

    /**
     * 检查 linkId 是否存在（排除自身）
     *
     * @param linkId 待检查的 linkId
     * @param excludeId 排除的主键 id，可为 null
     * @return true 如果存在且不是 excludeId
     */
    boolean checkLinkIdExists(String linkId, Long excludeId);

    /**
     * 根据 linkId 查询 linkConfigId
     *
     * @param linkId 链接ID
     * @return linkConfigId，如果不存在返回null
     */
    Long selectLinkConfigIdByLinkId(String linkId);
}


