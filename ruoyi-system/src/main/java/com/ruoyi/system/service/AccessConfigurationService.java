package com.ruoyi.system.service;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.AccessConfiguration;

public interface AccessConfigurationService {

    void checkIntercept(JSONObject payload, String domainName, String ip) throws Exception;

    Result<?> addConfig(AccessConfiguration config);
}
