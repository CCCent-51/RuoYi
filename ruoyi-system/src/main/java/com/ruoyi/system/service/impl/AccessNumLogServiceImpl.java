package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.UserSession;
import com.ruoyi.system.mapper.AccessNumLogMapper;
import com.ruoyi.system.service.AccessNumLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 访问量日志 Service 实现类（优化版）
 * 核心优化：性能提升、逻辑修复、代码规范
 */
@Slf4j
@Service
public class AccessNumLogServiceImpl implements AccessNumLogService {

    @Autowired
    private AccessNumLogMapper accessNumLogMapper;

    /**
     * 插入访问量日志（按 IP+日期去重，避免重复插入）
     *
     * @param accessNumLog 访问量日志
     */
    @Override
    public void insert(AccessNumLog accessNumLog) {
        // 1. 参数非空校验，避免空指针
        if (ObjectUtils.isEmpty(accessNumLog) || ObjectUtils.isEmpty(accessNumLog.getIp())
                || ObjectUtils.isEmpty(accessNumLog.getLoginTime())) {
            log.warn("插入访问量日志失败：参数为空（IP/登录时间不能为空）");
            return;
        }

        // 2. 存在性检查：改用 exists 查询（性能最优，仅返回是否存在，不查具体数据）
        boolean exists = existsByIpAndLoginDate(accessNumLog);
        if (exists) {
            log.debug("访问量日志已存在：IP={}，登录时间={}", accessNumLog.getIp(), accessNumLog.getLoginTime());
            return;
        }

        // 3. 插入数据
        try {
            accessNumLogMapper.insert(accessNumLog);
            log.debug("插入访问量日志成功：IP={}", accessNumLog.getIp());
        } catch (Exception e) {
            log.error("插入访问量日志失败：IP={}", accessNumLog.getIp(), e);
            throw new RuntimeException("插入访问量日志失败", e);
        }
    }

    /**
     * 按 IP+登录日期查询是否存在（存在性检查，性能最优）
     *
     * @param accessNumLog 访问量日志
     * @return true=存在，false=不存在
     */
    private boolean existsByIpAndLoginDate(AccessNumLog accessNumLog) {
        LambdaQueryWrapper<AccessNumLog> queryWrapper = new LambdaQueryWrapper<AccessNumLog>()
                .eq(AccessNumLog::getIp, accessNumLog.getIp())
                .eq(AccessNumLog::getLoginTime, accessNumLog.getLoginTime());

        // 若 MyBatis-Plus 版本 >= 3.5.0，可直接使用 mapper.exists(queryWrapper)
        // 兼容低版本：使用 selectCount 计数，判断是否 > 0
        long count = accessNumLogMapper.selectCount(queryWrapper);
        return count > 0;
    }

    /**
     * 条件查询访问量日志列表
     *
     * @param lambdaQueryWrapper 查询条件
     * @return 访问量日志列表
     */
    @Override
    public List<AccessNumLog> list(LambdaQueryWrapper<AccessNumLog> lambdaQueryWrapper) {
        // 空条件兼容：避免传入 null 导致查询全表（可选，根据业务需求调整）
        if (ObjectUtils.isEmpty(lambdaQueryWrapper)) {
            log.warn("查询访问量日志列表：查询条件为空，将返回空列表（若需全表查询，请传入 new LambdaQueryWrapper<>()）");
            return new ArrayList<>();
        }

        try {
            return accessNumLogMapper.selectList(lambdaQueryWrapper);
        } catch (Exception e) {
            log.error("查询访问量日志列表失败", e);
            throw new RuntimeException("查询访问量日志列表失败", e);
        }
    }

    @Override
    public long count(LambdaQueryWrapper<AccessNumLog> objectLambdaQueryWrapper) {
        return accessNumLogMapper.selectCount(objectLambdaQueryWrapper);
    }
}