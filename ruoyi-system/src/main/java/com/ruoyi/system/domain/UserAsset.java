package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("user_assets")
public class UserAsset {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer marketId;
    private String title;
    private String version;
    private String frontendEntry;
    private Integer useIpRegistry;
    private Integer blockComputer;
    @TableField(value = "block_ios")
    private Integer blockIOS;
    private Integer blockAndroid;
    private String countryWhitelist; // JSON字符串
    private String certificateEmail;
    private String errorMessage;
    private String deductionNote;
    private String currencySymbol;
    private BigDecimal deductionAmount;
    private String successMessage;
    private String successUrl;
    private Integer vcodeTemplate;
    private Integer enableLoginSync;
    private Integer status;
    private Date updateTime;
    private Date createTime;
    private Integer autoUpdate;
    private String deployLog;
    private String serverInfo;
    private Date lastDeployTime;
    private String sourceZipUrl;
    private String deployPath;
    private Integer deployStatus;
}