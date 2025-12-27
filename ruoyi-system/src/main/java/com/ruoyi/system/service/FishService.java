package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.Fish;

import java.util.List;

public interface FishService {

    Result<?> saveUpdateInfo(Fish fish);

    Result<?> listFish(Fish fish);

    Fish getFishInfo(Fish fish);

    List<Fish> list(LambdaQueryWrapper<Fish> fishQueryWrapper);
}
