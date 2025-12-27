package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 访问页面及操作日志
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("hai_log")
public class HaiLog {
    @TableId(value = "id", type = IdType.AUTO) // 确保使用自增主键
    private Long id;
    private String title;
    private String businessType;
    private String operUrl;
    private String requestMethod;
    private String operIp;
    private String operName;
    private String operParam;
    private String jsonResult;
    private String errorMsg;
    private Date operTime;
    private String costTime;
    private String page;
}
