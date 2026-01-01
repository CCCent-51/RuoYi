package com.ruoyi.system.domain.dto;

import lombok.Data; /**
 * 发卡机构DTO
 */
@Data
public class BinIssuerDTO {
    private String name;    // 发卡机构名称
    private String website; // 发卡机构官网
    private String phone;   // 发卡机构电话
}
