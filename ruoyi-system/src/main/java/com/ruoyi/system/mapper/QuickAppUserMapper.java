package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.QuickAppUser;

/**
 * 快应用用户表Mapper接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface QuickAppUserMapper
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
     * 删除快应用用户表
     *
     * @param id 快应用用户表主键
     * @return 结果
     */
    public int deleteQuickAppUserById(Long id);

    /**
     * 批量删除快应用用户表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQuickAppUserByIds(Long[] ids);

    /**
     * 根据时间范围分页查询未计算完成的用户ID列表
     *
     * @param startTime 开始时间（秒级时间戳）
     * @param endTime 结束时间（秒级时间戳）
     * @param lastId 上一页最后ID，用于分页
     * @param pageSize 页大小
     * @return 用户ID列表
     */
    public List<Long> selectUncalculatedUserIdsByTimeRange(@Param("startTime") Integer startTime,
                                                           @Param("endTime") Integer endTime,
                                                           @Param("lastId") Long lastId,
                                                           @Param("pageSize") Integer pageSize);

    /**
     * 更新用户指标计算结果
     *
     * @param quickAppUser 用户信息
     * @return 结果
     */
    public int updateUserMetrics(QuickAppUser quickAppUser);

    /**
     * 分页查询高价值用户ID列表
     *
     * @param userKey 用户key
     * @param userLevel 用户分层
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param lastId 最后查询的ID，用于分页
     * @param pageSize 分页大小
     * @return 用户ID列表
     */
    public List<Long> selectHighValueUserIds(@Param("userKey") String userKey,
                                             @Param("userLevel") Integer userLevel,
                                             @Param("startTime") Integer startTime,
                                             @Param("endTime") Integer endTime,
                                             @Param("lastId") Long lastId,
                                             @Param("pageSize") Integer pageSize);

    /**
     * 根据用户ID查询用户详情
     *
     * @param userId 用户ID
     * @return 用户详情
     */
    public QuickAppUser selectQuickAppUserDetailById(Long userId);

    /**
     * 更新用户回传状态
     *
     * @param userId 用户ID
     * @param callbacked 回传状态
     * @param callbackTime 回传时间
     * @param userKey 用户key
     * @return 结果
     */
    public int updateUserCallbackStatusWithKey(@Param("userId") Long userId,
                                               @Param("callbacked") String callbacked,
                                               @Param("callbackTime") Integer callbackTime,
                                               @Param("callbackType") Integer callbackType,
                                               @Param("userKey") String userKey);

    /**
     * 回传列表分页查询
     *
     * @param query 查询参数
     * @return 用户列表
     */
    public List<QuickAppUser> selectCallbackList(com.ruoyi.system.domain.dto.CallbackListQueryDTO query);
}
