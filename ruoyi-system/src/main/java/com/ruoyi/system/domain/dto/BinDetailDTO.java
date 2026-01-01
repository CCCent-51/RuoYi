package com.ruoyi.system.domain.dto;

import lombok.Data; /**
 * BIN核心详情DTO
 */
@Data
public class BinDetailDTO {
    private boolean valid; // BIN是否有效
    private Long number;   // BIN号码（6位）
    private Integer length; // BIN长度
    private String scheme; // 卡组织方案（如VISA）
    private String brand;  // 卡品牌（如VISA）
    private String type;   // 卡类型（如CREDIT）
    private String level;  // 卡等级（如PURCHASING WITH FLEET）
    private String currency; // 卡默认货币（如USD）
    private BinIssuerDTO issuer; // 发卡机构信息
    private BinCountryDTO country; // 发卡国家信息
}
