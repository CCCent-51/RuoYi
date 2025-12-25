package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class StepDTO {
    private String pageName;        // 页面名称（page_access_link.page_name）
    private List<Map<String, String>> data; // 改为List，存储该页面的所有历史数据（含最新）
}
