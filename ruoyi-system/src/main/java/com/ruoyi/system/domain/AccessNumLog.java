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
}
