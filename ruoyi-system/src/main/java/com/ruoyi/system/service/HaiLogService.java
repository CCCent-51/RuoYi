package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.HaiLog;

import java.util.List;

public interface HaiLogService {

    List<HaiLog> selectHaiLogList(LambdaQueryWrapper<HaiLog> queryWrapper);

    Result saveLog(HaiLog haiLog);

    Result<?> listByIps(List<String> ips);
}
