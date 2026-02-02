package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.GenerateKeyUtils;
import com.ruoyi.system.mapper.QuickAppUserMapper;
import com.ruoyi.system.domain.QuickAppUser;
import com.ruoyi.system.service.IQuickAppUserService;

/**
 * 快应用用户表服务实现
 *
 * @author ruoyi
 * @date 2025-01-18
 */
@Service
public class QuickAppUserServiceImpl implements IQuickAppUserService
{
    @Autowired
    private QuickAppUserMapper quickAppUserMapper;

    /**
     * 查询快应用用户表
     *
     * @param id 快应用用户表主键
     * @return 快应用用户表
     */
    @Override
    public QuickAppUser selectQuickAppUserById(Long id)
    {
        return quickAppUserMapper.selectQuickAppUserById(id);
    }

    /**
     * 查询快应用用户表列表
     *
     * @param quickAppUser 快应用用户表
     * @return 快应用用户表
     */
    @Override
    public List<QuickAppUser> selectQuickAppUserList(QuickAppUser quickAppUser)
    {
        return quickAppUserMapper.selectQuickAppUserList(quickAppUser);
    }

    /**
     * 新增快应用用户表
     *
     * @param quickAppUser 快应用用户表
     * @return 结果
     */
    @Override
    public int insertQuickAppUser(QuickAppUser quickAppUser)
    {
        // 生成user_key
        generateAndSetUserKey(quickAppUser);
        return quickAppUserMapper.insertQuickAppUser(quickAppUser);
    }

    /**
     * 修改快应用用户表
     *
     * @param quickAppUser 快应用用户表
     * @return 结果
     */
    @Override
    public int updateQuickAppUser(QuickAppUser quickAppUser)
    {
        // 生成user_key
        generateAndSetUserKey(quickAppUser);
        return quickAppUserMapper.updateQuickAppUser(quickAppUser);
    }

    /**
     * 批量删除快应用用户表
     *
     * @param ids 需要删除的快应用用户表主键
     * @return 结果
     */
    @Override
    public int deleteQuickAppUserByIds(Long[] ids)
    {
        return quickAppUserMapper.deleteQuickAppUserByIds(ids);
    }

    /**
     * 删除快应用用户表信息
     *
     * @param id 快应用用户表主键
     * @return 结果
     */
    @Override
    public int deleteQuickAppUserById(Long id)
    {
        return quickAppUserMapper.deleteQuickAppUserById(id);
    }

    /**
     * 根据时间范围分页查询未计算完成的用户ID列表
     *
     * @param startTime 开始时间（秒级时间戳）
     * @param endTime 结束时间（秒级时间戳）
     * @param lastId 上一页最后ID，用于分页
     * @param pageSize 页大小
     * @return 用户ID列表
     */
    @Override
    public List<Long> selectUncalculatedUserIdsByTimeRange(Integer startTime, Integer endTime, Long lastId, Integer pageSize)
    {
        return quickAppUserMapper.selectUncalculatedUserIdsByTimeRange(startTime, endTime, lastId, pageSize);
    }

    /**
     * 更新用户指标计算结果
     *
     * @param quickAppUser 用户信息
     * @return 结果
     */
    @Override
    public int updateUserMetrics(QuickAppUser quickAppUser)
    {
        generateAndSetUserKey(quickAppUser);
        return quickAppUserMapper.updateUserMetrics(quickAppUser);
    }

    /**
     * 生成并设置用户key
     *
     * @param quickAppUser 用户对象
     */
    private void generateAndSetUserKey(QuickAppUser quickAppUser) {
        String userKey = generateUserKey(quickAppUser.getUaLinkId(), quickAppUser.getUaGroupId(),
                quickAppUser.getCalcCompleted(), quickAppUser.getCallbacked());
        quickAppUser.setUserKey(userKey);
    }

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
    @Override
    public int updateUserCallbackStatus(Long userId, String callbacked, Integer callbackTime, Integer callbackType,
                                       String uaLinkId, String uaGroupId, String calcCompleted) {
        // 生成新的userKey（callbacked状态改变后）
        String newUserKey = generateUserKey(uaLinkId, uaGroupId, calcCompleted, callbacked);

        // 更新数据库
        return quickAppUserMapper.updateUserCallbackStatusWithKey(userId, callbacked, callbackTime, callbackType, newUserKey);
    }

    /**
     * 生成用户key
     *
     * @param uaLinkId 推广链接ID
     * @param uaGroupId 推广广告组ID
     * @param calcCompleted 计算完成状态
     * @param callbacked 回传状态
     * @return 用户key字符串
     */
    private String generateUserKey(String uaLinkId, String uaGroupId, String calcCompleted, String callbacked) {
        return GenerateKeyUtils.generateUserKey(uaLinkId, uaGroupId, calcCompleted, callbacked);
    }
}
