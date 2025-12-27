package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.annotation.OperLog;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.Fish;
import com.ruoyi.system.mapper.FishMapper;
import com.ruoyi.system.service.FishService;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Log4j2
public class FishServiceImpl implements FishService {

    @Autowired
    private FishMapper fishMapper;

    @OperLog(value = "保存/更新提交信息")
    @Override
    public Result<?> saveUpdateInfo(Fish fish) {
        Fish oneFish = fishMapper.selectOne(new LambdaQueryWrapper<Fish>() {{
            eq(Fish::getIp, fish.getIp());
        }});
        if (ObjectUtils.isEmpty(oneFish)) {
            fishMapper.insert(fish);
        } else {
            fishMapper.update(fish, new LambdaQueryWrapper<Fish>() {{
                eq(Fish::getIp, fish.getIp());
            }});
        }
        return null;
    }

    @Override
    public Result<?> listFish(Fish fish) {
        LambdaQueryWrapper<Fish> fishLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtils.isNotEmpty(fish.getIp()))
            fishLambdaQueryWrapper.eq(Fish::getIp, fish.getIp());
        return null;
    }

    @Override
    public Fish getFishInfo(Fish fish) {
        return fishMapper.selectOne(new LambdaQueryWrapper<Fish>() {{
            eq(Fish::getIp, fish.getIp());
        }});
    }

    @Override
    public List<Fish> list(LambdaQueryWrapper<Fish> wrapper) {
        return fishMapper.selectList(wrapper);
    }
}

