package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.SysControlLog;
import com.ruoyi.system.mapper.SysControlLogMapper;
import com.ruoyi.system.service.SysControlLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class SysControlLogServiceImpl implements SysControlLogService {

    @Autowired
    private SysControlLogMapper sysControlLogMapper;

    /**
     * 分页查询系统访问控制日志（优化方法名，与接口对齐）
     */
    @Override
    public IPage<SysControlLog> selectSysControlLogPage(Page<SysControlLog> page, LambdaQueryWrapper<SysControlLog> queryWrapper) {
        // 复用MyBatis-Plus的selectPage方法，实现分页查询
        return sysControlLogMapper.selectPage(page, queryWrapper);
    }

    /**
     * 保存日志（优化方法名，与接口对齐）
     */
    @Override
    public Result saveSysControlLog(SysControlLog sysControlLog) {
        int insertCount = sysControlLogMapper.insert(sysControlLog);
        return insertCount > 0 ? Result.OK("日志保存成功") : Result.FAIL("日志添加失败");
    }

    /**
     * 批量删除日志（补充缺失方法）
     * @Transactional 保证删除操作的原子性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteSysControlLogByIds(Integer[] logIds) {
        if (logIds == null || logIds.length == 0) {
            return Result.FAIL("请选择需要删除的日志");
        }
        // 批量删除（MyBatis-Plus自带批量删除方法）
        int deleteCount = sysControlLogMapper.deleteBatchIds(Arrays.asList(logIds));
        return deleteCount > 0 ? Result.OK("成功删除" + deleteCount + "条日志") : Result.FAIL("日志删除失败");
    }

    /**
     * 清空所有日志（补充缺失方法）
     * @Transactional 保证清空操作的原子性，异常时回滚
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result cleanSysControlLog() {
        // 无条件删除所有日志
        int deleteCount = sysControlLogMapper.delete(new LambdaQueryWrapper<>());
        return deleteCount >= 0 ? Result.OK("成功清空所有日志，共清理" + deleteCount + "条记录") : Result.FAIL("日志清空失败");
    }

    /**
     * 查询所有日志（无分页，用于导出功能，补充缺失方法）
     */
    @Override
    public List<SysControlLog> selectSysControlLogList(LambdaQueryWrapper<SysControlLog> queryWrapper) {
        return sysControlLogMapper.selectList(queryWrapper);
    }
}