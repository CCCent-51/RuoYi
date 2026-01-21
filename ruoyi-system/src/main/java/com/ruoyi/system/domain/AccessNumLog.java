package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 同ip访问数量
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("access_num_log")
public class AccessNumLog {
    @TableId(value = "id", type = IdType.AUTO)
    private int id;
    private String ip;
    private Date loginTime;
    private Integer visitCount; // 当日访问次数
    private String visitDate; // 访问日期（格式：yyyy-MM-dd，作为按天统计的核心维度）
}
