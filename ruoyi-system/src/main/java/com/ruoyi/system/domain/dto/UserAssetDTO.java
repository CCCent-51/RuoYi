package com.ruoyi.system.domain.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class UserAssetDTO {
    private Long id;
    private Integer marketId;
    private String title;
    private String version;
    private String marketTitle;
    private String marketCover;
    private String officialWebsite;
    private String description;
    private Integer autoUpdate;
    private String deployLog;
    private String serverInfo;
    private Date lastDeployTime;
    private String sourceZipUrl;
    private String deployPath;
    private Integer deployStatus;

    // 新增市场状态字段
    private Integer marketStatus;
    private Date marketUpdateTime;

    // 域名配置
    private String frontendEntry;
    private List<String> fullUrl; // 域名列表

    // 安全拦截
    private Integer useIpRegistry;
    private Integer blockComputer;
    private Integer blockIOS;
    private Integer blockAndroid;
    private List<String> countryWhitelist; // 国家白名单
    private String certificateEmail;
    private String errorMessage;

    // 支付配置
    private String deductionNote;
    private String currencySymbol;
    private BigDecimal deductionAmount;
    private String successMessage;
    private String successUrl;
    private Integer vcodeTemplate; // 对应数据库的 vcode_template
    private Integer enableLoginSync;

    // 状态和时间
    private Integer status;
    private Date updateTime;
    private Date createTime;

    // 域名对象列表
    private List<AssetDomainDTO> domains;
}