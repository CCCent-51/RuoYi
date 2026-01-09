package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName(value = "deploy_logs")
public class DeployLog {
    @TableId(type =  IdType.AUTO)
    private Long id;
    private Long assetId;
    private Date startTime;
    private Date endTime;
    private String deployPath;
    private String status;
    private String message;
    private Date createTime;
}
