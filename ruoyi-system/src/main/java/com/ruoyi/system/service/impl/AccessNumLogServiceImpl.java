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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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

    // 日期格式化（线程安全，推荐使用ThreadLocal）
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMATTER =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));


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
            log.debug("今日该IP已访问过，无需重复插入：IP={}，访问日期={}",
                    accessNumLog.getIp(), DATE_FORMATTER.get().format(accessNumLog.getLoginTime()));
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
        // 1. 构建当日时间范围：00:00:00 到 23:59:59
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(accessNumLog.getLoginTime());
        // 重置为当日00:00:00
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startTime = calendar.getTime();

        // 重置为当日23:59:59
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endTime = calendar.getTime();

        // 2. 构建查询条件：IP相等 + 登录时间在当日范围内
        LambdaQueryWrapper<AccessNumLog> queryWrapper = new LambdaQueryWrapper<AccessNumLog>()
                .eq(AccessNumLog::getIp, accessNumLog.getIp())
                .between(AccessNumLog::getLoginTime, startTime, endTime);

        // 3. 存在性校验（count > 0 即存在）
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
    public long count() {
        // 构建当日时间范围
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startTime = calendar.getTime();

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endTime = calendar.getTime();

        LambdaQueryWrapper<AccessNumLog> wrapper = new LambdaQueryWrapper<AccessNumLog>()
                .between(AccessNumLog::getLoginTime, startTime, endTime);
        return accessNumLogMapper.selectCount(wrapper);
    }
}