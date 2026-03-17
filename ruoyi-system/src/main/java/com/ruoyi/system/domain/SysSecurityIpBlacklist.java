package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.util.Date;

@Data
@TableName("sys_security_ip_blacklist")
public class SysSecurityIpBlacklist {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ipOrCidr;
    private Integer matchType; // 1-精确IP, 2-CIDR
    private String threatType;
    private Integer riskLevel;
    private String source;
    private Date expireTime;
    private Integer status;
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private String createBy;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}