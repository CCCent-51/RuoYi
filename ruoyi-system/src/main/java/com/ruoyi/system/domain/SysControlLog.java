package com.ruoyi.system.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 系统访问控制日志（对应sys_control_log表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_control_log")
public class SysControlLog {
    /**
     * 访问日志主键ID（自增）
     */
    @ExcelProperty(value = "日志编号", index = 0) // value：Excel表头名称；index：列排序（越小越靠左）
    @ColumnWidth(10) // 列宽，适配内容显示
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 日志标题（如：用户数据访问、请求访问历史）
     */
    @ExcelProperty(value = "系统模块", index = 1)
    @ColumnWidth(20)
    private String title;

    /**
     * 业务类型（对应系统枚举：如ACCESS_CONTRO等）
     */
    @ExcelProperty(value = "操作类型", index = 2)
    @ColumnWidth(15)
    private String businessType;

    /**
     * 访问域名/URL
     */
    @ExcelProperty(value = "访问域名", index = 3)
    @ColumnWidth(30)
    private String domainUrl;

    /**
     * 操作客户端IP地址
     */
    @ExcelProperty(value = "操作地址", index = 4)
    @ColumnWidth(15)
    private String operIp;

    /**
     * 客户端User-Agent信息（浏览器/设备标识）
     */
    @ExcelProperty(value = "客户端标识", index = 5)
    @ColumnWidth(50)
    private String userAgent;

    /**
     * 客户端扩展信息（JSON格式存储额外客户端参数，保证原子性）
     */
    @ExcelProperty(value = "客户端扩展信息", index = 6)
    @ColumnWidth(40)
    private String clientInfo;

    /**
     * 是否被拦截：0-未拦截，1-已拦截
     */
    @ExcelProperty(value = "拦截状态", index = 7)
    @ColumnWidth(12)
    private Integer isInterception;

    /**
     * 拦截提示信息（未拦截时为空）
     */
    @ExcelProperty(value = "拦截提示信息", index = 8)
    @ColumnWidth(30)
    private String interceptionMessage;

    /**
     * 访问操作时间（默认当前时间，无需手动插入）
     */
    @ExcelProperty(value = "操作时间", index = 9)
    @ColumnWidth(20)
    private Date operTime;
}