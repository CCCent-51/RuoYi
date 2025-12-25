package com.ruoyi.system.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class TrackQueryDTO {
    private String domain;          // 域名模糊查询
    private String cardFilter;      // 卡头过滤
    private String dataDetail;      // 数据详情模糊查询
    private List<String> searchTime;// 时间范围 [开始时间, 结束时间]
    private Boolean onlyLogin;      // 仅登录页
    private Boolean onlyShowCard;   // 仅显示填卡
    private Boolean onlySMS;        // 仅验证码
    private Integer pageNum = 1;    // 页码
    private Integer pageSize = 10;  // 页大小
    private Integer offset;  // 页大小
}
