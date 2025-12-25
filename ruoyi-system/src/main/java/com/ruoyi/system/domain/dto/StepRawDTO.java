package com.ruoyi.system.domain.dto;

import lombok.Data;
import java.util.Map;

/**
 * 临时DTO：接收MyBatis查询的原始步骤数据（单条Map）
 */
@Data
public class StepRawDTO {
    private String pageName;        // 页面名称
    private Map<String, String> data; // 单条页面数据（适配MyBatis查询）
}