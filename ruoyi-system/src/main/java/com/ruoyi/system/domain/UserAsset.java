package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_assets")
public class UserAsset {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer marketId;
    private String title;
    private String version;
    private String frontendEntry;
    private Integer useIpRegistry;
    private Integer blockComputer;
    private Integer blockIos;
    private Integer blockAndroid;
    private String countryWhitelist;
    private String deductionNote;
    private String currencySymbol;
    private BigDecimal deductionAmount;
    private String vcodeTemplate;
    private Integer enableLoginSync;
    private Integer status;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;
}