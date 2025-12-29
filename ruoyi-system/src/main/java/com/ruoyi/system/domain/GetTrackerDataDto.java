package com.ruoyi.system.domain;

import com.ruoyi.system.domain.dto.TrackDataDTO;
import lombok.Data;

import java.util.List;

@Data
public class GetTrackerDataDto {
    private Long allAccessNum; // 总访问量
    private Integer todayAccessNum; // 今日访问量
    private Long allFish; // 总上鱼数
    private Long todayFish; // 今日上鱼数
    private String allConversion; // 总转化率
    private String todayConversion; // 今日转化率
}
