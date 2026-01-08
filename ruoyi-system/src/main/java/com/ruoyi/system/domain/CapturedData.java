package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.util.Date;
import java.util.Map;

@Data
public class CapturedData {
    private Integer id;
    private Integer assetId;
    private Integer marketId;
    private String domain;
    private String mainAccount;
    private String ipAddress;
    private String location;
    private String deviceType;

    // 使用 Map 接收 JSON 字段，JacksonTypeHandler 自动转换
    private String payload; 
    
    private Integer isRead;
    private Date createTime;
}