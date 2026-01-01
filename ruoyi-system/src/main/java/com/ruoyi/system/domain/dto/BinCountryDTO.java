package com.ruoyi.system.domain.dto;

import lombok.Data; /**
 * 发卡国家DTO
 */
@Data
public class BinCountryDTO {
    private String country; // 国家名称（如UNITED STATES）
    private String numeric; // 国家数字编码（如840）
    private String capital; // 国家首都
    private String idd;     // 国际直拨电话代码（如1）
    private String alpha2;  // 国家二位字母编码（如US）
    private String alpha3;  // 国家三位字母编码（如USA）
    private String language; // 国家语言（如English）
    private String language_code; // 语言编码（如EN）
    private Double latitude; // 国家纬度
    private Double longitude; // 国家经度
}
