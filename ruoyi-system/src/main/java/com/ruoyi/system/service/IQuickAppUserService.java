package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.QuickAppUser;

/**
 * 快应用用户表服务接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface IQuickAppUserService
{
    /**
     * 查询快应用用户表
     *
     * @param id 快应用用户表主键
     * @return 快应用用户表
     */
    public QuickAppUser selectQuickAppUserById(Long id);

    /**
     * 查询快应用用户表列表
     *
     * @param quickAppUser 快应用用户表
     * @return 快应用用户表集合
     */
    public List<QuickAppUser> selectQuickAppUserList(QuickAppUser quickAppUser);

    /**
     * 新增快应用用户表
     *
     * @param quickAppUser 快应用用户表
     * @return 结果
     */
    public int insertQuickAppUser(QuickAppUser quickAppUser);

    /**
     * 修改快应用用户表
     *
     * @param quickAppUser 快应用用户表
     * @return 结果
     */
    public int updateQuickAppUser(QuickAppUser quickAppUser);

    /**
     * 批量删除快应用用户表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQuickAppUserByIds(Long[] ids);

    /**
     * 删除快应用用户表信息
     *
     * @param id 快应用用户表主键
     * @return 结果
     */
    public int deleteQuickAppUserById(Long id);

    /**
     * 根据时间范围分页查询未计算完成的用户ID列表
     *
     * @param startTime 开始时间（秒级时间戳）
     * @param endTime 结束时间（秒级时间戳）
     * @param lastId 上一页最后ID，用于分页
     * @param pageSize 页大小
     * @return 用户ID列表
     */
    public List<Long> selectUncalculatedUserIdsByTimeRange(Integer startTime, Integer endTime, Long lastId, Integer pageSize);

    /**
     * 更新用户指标计算结果
     *
     * @param quickAppUser 用户信息
     * @return 结果
     */
    public int updateUserMetrics(QuickAppUser quickAppUser);

    /**
     * 更新用户回传状态
     *
     * @param userId 用户ID
     * @param callbacked 回传状态
     * @param callbackTime 回传时间
     * @param uaLinkId 推广链接ID（用于生成userKey）
     * @param uaGroupId 推广广告组ID（用于生成userKey）
     * @param calcCompleted 计算完成状态（用于生成userKey）
     * @return 结果
     */
    public int updateUserCallbackStatus(Long userId, String callbacked, Integer callbackTime, Integer callbackType,
                                       String uaLinkId, String uaGroupId, String calcCompleted);
}
