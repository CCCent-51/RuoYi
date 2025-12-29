package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("access_intercept_ip_type")
public class AccessInterceptIpType {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long configId; // 关联主表id
    private String ipType;
    private Date createTime;
}