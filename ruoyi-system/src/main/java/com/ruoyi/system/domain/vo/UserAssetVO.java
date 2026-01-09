package com.ruoyi.system.domain.vo;

import com.ruoyi.system.domain.UserAsset;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserAssetVO {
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
    private Integer vcodeTemplate;
    private Integer enableLoginSync;
    private Integer status;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;
    // 关联 source_market 表的字段
    private String category;
    private String cover;
    private String officialWebsite;
    private String description;
    private String currentVersion;
    private String basePath;
    // 如果有 domain_list 等业务字段也可以放在这里
}