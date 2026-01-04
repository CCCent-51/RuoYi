package com.ruoyi.system.domain.dto;

import lombok.Data;

@Data
public class TrendDataDto {
    private String day;          // 日期，格式 MM-dd
    private Long accessCount;    // 访问量
    private Long fishCount;      // 上鱼量
}