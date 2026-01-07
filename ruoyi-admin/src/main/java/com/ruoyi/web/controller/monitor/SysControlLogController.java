package com.ruoyi.web.controller.monitor;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.SysControlLog;
import com.ruoyi.system.service.SysControlLogService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 系统访问控制日志 前端控制器
 */
@RestController
@RequestMapping("/info")
public class SysControlLogController {

    @Autowired
    private SysControlLogService sysControlLogService;

    /**
     * 分页查询系统访问控制日志列表（支持多条件筛选 + 排序）
     * @param pageNum 页码（默认第1页）
     * @param pageSize 每页条数（默认10条）
     * @param sysControlLog 查询条件（标题、业务类型、IP、拦截状态等）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result<IPage<SysControlLog>> selectSysControlLogList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            SysControlLog sysControlLog // 接收前端传递的查询条件
    ) {
        // 1. 构建分页对象
        Page<SysControlLog> page = new Page<>(pageNum, pageSize);

        // 2. 构建查询条件（LambdaQueryWrapper 自动驼峰转下划线，避免硬编码）
        LambdaQueryWrapper<SysControlLog> queryWrapper = new LambdaQueryWrapper<>();

        // 多条件筛选：先判空，避免null值查询
        if (StringUtils.isNotBlank(sysControlLog.getTitle())) {
            queryWrapper.like(SysControlLog::getTitle, sysControlLog.getTitle());
        }
        if (StringUtils.isNotBlank(sysControlLog.getBusinessType())) {
            queryWrapper.eq(SysControlLog::getBusinessType, sysControlLog.getBusinessType());
        }
        if (StringUtils.isNotBlank(sysControlLog.getOperIp())) {
            queryWrapper.like(SysControlLog::getOperIp, sysControlLog.getOperIp());
        }
        if (sysControlLog.getIsInterception() != null) {
            queryWrapper.eq(SysControlLog::getIsInterception, sysControlLog.getIsInterception());
        }
        if (StringUtils.isNotBlank(sysControlLog.getDomainUrl())) {
            queryWrapper.like(SysControlLog::getDomainUrl, sysControlLog.getDomainUrl());
        }

        // 3. 默认按操作时间倒序（最新日志在前）
        queryWrapper.orderByDesc(SysControlLog::getOperTime);

        // 4. 调用Service分页查询（优化方法调用，与新Service接口对齐）
        IPage<SysControlLog> pageResult = sysControlLogService.selectSysControlLogPage(page, queryWrapper);

        // 5. 返回分页结果
        return Result.OK(pageResult);
    }

    /**
     * 批量删除系统访问控制日志（补充缺失接口，兼容前端批量删除）
     * @param logIds 日志主键ID数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{logIds}")
    public Result deleteSysControlLog(@PathVariable Integer[] logIds) {
        return sysControlLogService.deleteSysControlLogByIds(logIds);
    }

    /**
     * 清空所有系统访问控制日志（补充缺失接口，兼容前端清空操作）
     * @return 操作结果
     */
    @DeleteMapping("/clean")
    public Result cleanSysControlLog() {
        return sysControlLogService.cleanSysControlLog();
    }

    /**
     * 导出系统访问控制日志（补充缺失接口，兼容前端导出功能）
     * @param sysControlLog 查询条件
     * @param response 响应对象（用于下载文件）
     */
        @GetMapping("/export")
        public void exportSysControlLog(SysControlLog sysControlLog, HttpServletResponse response) {
            try {
                // 1. 构建查询条件
                LambdaQueryWrapper<SysControlLog> queryWrapper = new LambdaQueryWrapper<>();
                if (StringUtils.isNotBlank(sysControlLog.getTitle())) {
                    queryWrapper.like(SysControlLog::getTitle, sysControlLog.getTitle());
                }
                if (StringUtils.isNotBlank(sysControlLog.getBusinessType())) {
                    queryWrapper.eq(SysControlLog::getBusinessType, sysControlLog.getBusinessType());
                }
                if (StringUtils.isNotBlank(sysControlLog.getOperIp())) {
                    queryWrapper.like(SysControlLog::getOperIp, sysControlLog.getOperIp());
                }
                if (sysControlLog.getIsInterception() != null) {
                    queryWrapper.eq(SysControlLog::getIsInterception, sysControlLog.getIsInterception());
                }
                if (StringUtils.isNotBlank(sysControlLog.getDomainUrl())) {
                    queryWrapper.like(SysControlLog::getDomainUrl, sysControlLog.getDomainUrl());
                }
                queryWrapper.orderByDesc(SysControlLog::getOperTime);

                // 2. 查询所有符合条件的日志
                List<SysControlLog> logList = sysControlLogService.selectSysControlLogList(queryWrapper);

                // 3. 设置Excel响应头（解决中文文件名乱码 + 告诉浏览器下载文件）
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setCharacterEncoding("utf-8");
                // 文件名编码：避免中文乱码
                String fileName = URLEncoder.encode("系统访问控制日志", "UTF-8").replaceAll("\\+", "%20");
                // 设置响应头：指定文件名和下载方式
                response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");

                // 4. EasyExcel写入响应流，完成导出
                EasyExcel.write(response.getOutputStream(), SysControlLog.class)
                        .sheet("系统访问控制日志列表") // Excel工作表名称
                        .doWrite(logList); // 写入数据列表

            } catch (Exception e) {
                // 异常处理：避免接口报错，可返回错误信息（若需要）
                e.printStackTrace();
                // 若需向前端返回错误提示，可通过响应流写入JSON（可选）
                response.setContentType("application/json;charset=utf-8");
                try {
                    response.getWriter().write("{\"code\":500,\"msg\":\"日志导出失败：" + e.getMessage() + "\"}");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        }
}