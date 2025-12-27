package com.ruoyi.system.domain;

import lombok.Data;

import java.util.List;

@Data
public class GetFishDto {
    private Fish fishInfo;
    private List<HaiLog> haiLogs;
    // 访问量
    private String allAccessNum;
    private String todayAccessNum;
    // 上鱼
    private String AllFish;
    private String todayFish;
    // 转化率
    private String allConversion;
    private String todayConversion;

}
