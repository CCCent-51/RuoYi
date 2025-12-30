package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.SysControlLog;

import java.util.List;

/**
 * 系统访问控制日志 业务层接口
 */
public interface SysControlLogService {

    /**
     * 分页查询系统访问控制日志列表
     * @param page 分页对象
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    IPage<SysControlLog> selectSysControlLogPage(Page<SysControlLog> page, LambdaQueryWrapper<SysControlLog> queryWrapper);

    /**
     * 保存系统访问控制日志
     * @param sysControlLog 日志信息
     * @return 操作结果
     */
    Result saveSysControlLog(SysControlLog sysControlLog);

    /**
     * 批量删除系统访问控制日志
     * @param logIds 日志主键ID数组
     * @return 操作结果
     */
    Result deleteSysControlLogByIds(Integer[] logIds);

    /**
     * 清空所有系统访问控制日志
     * @return 操作结果
     */
    Result cleanSysControlLog();

    /**
     * 查询所有系统访问控制日志（无分页，用于导出）
     * @param queryWrapper 查询条件
     * @return 日志列表
     */
    List<SysControlLog> selectSysControlLogList(LambdaQueryWrapper<SysControlLog> queryWrapper);
}