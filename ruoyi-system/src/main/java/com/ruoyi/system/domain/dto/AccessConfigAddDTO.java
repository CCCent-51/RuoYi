package com.ruoyi.system.domain.dto;

import com.ruoyi.system.domain.AccessConfiguration;
import lombok.Data;
import java.util.List;

@Data
public class AccessConfigAddDTO {
    // 主表配置
    private AccessConfiguration accessConfiguration;
    // 国家黑名单列表
    private List<String> countryBlackList;
    // 设备拦截列表
    private List<String> clientInterceptList;
    // IP类型拦截列表
    private List<String> ipTypeInterceptList;
}