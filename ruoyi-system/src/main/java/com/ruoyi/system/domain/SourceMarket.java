package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("source_market")
public class SourceMarket {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String category;
    private String cover;
    private String officialWebsite;
    private String description;
    private String currentVersion;
    private String basePath;
    private LocalDateTime createTime;
}