package com.ruoyi.web.controller.hai;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.Result;
import com.ruoyi.system.domain.AccessNumLog;
import com.ruoyi.system.domain.Fish;
import com.ruoyi.system.domain.GetFishDto;
import com.ruoyi.system.domain.HaiLog;
import com.ruoyi.system.service.AccessNumLogService;
import com.ruoyi.system.service.FishService;
import com.ruoyi.system.service.HaiLogService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/info")
public class ObtainLogController {

    @Autowired
    private AccessNumLogService accessNumLogService;

    @Autowired
    private HaiLogService haiLogService;

    @Autowired
    private FishService fishService;

    /**
     * 访问情况
     *
     * @return
     */
    @GetMapping("/law")
    public Result<?> numLaw() {

        List<Fish> allFishList = fishService.list(new LambdaQueryWrapper<>());
        // 总上鱼
        long allFish = allFishList.stream().filter(fish -> {
            if (ObjectUtils.isNotEmpty(fish.getBankNum())) return true;
            return false;
        }).count();
        // 总转化
        String allConversion = String.valueOf(((double) allFish / (double) allFishList.size()));
        // 今日访问量
        List<Date> todayIps = accessNumLogService.list(new LambdaQueryWrapper<AccessNumLog>() {{
            eq(AccessNumLog::getLoginTime, new Date());
        }}).stream().map(AccessNumLog::getLoginTime).collect(Collectors.toList());
        // 今日上鱼数量
        long todayFish = fishService.list(new LambdaQueryWrapper<Fish>() {{
            in(Fish::getIp, todayIps);
        }}).stream().filter(fish -> {
            if (ObjectUtils.isNotEmpty(fish.getBankNum())) return true;
            return false;
        }).count();
        // 日转化
        String todayConversion = String.valueOf((double) todayFish / (double) todayIps.size());
        GetFishDto getFishDto = new GetFishDto() {{
            setAllAccessNum(String.valueOf(accessNumLogService.list(new LambdaQueryWrapper<>()).size()));
            setTodayAccessNum(String.valueOf(todayIps.size()));
            setAllFish(String.valueOf(allFish));
            setTodayFish(String.valueOf(todayFish));
            setAllConversion(allConversion);
            setTodayConversion(todayConversion);
    }};
        return Result.ok(getFishDto);
    }





    /**
     * 对应ip操作日志
     *
     * @param ips
     * @return
     */
    @PostMapping("/ipLogs")
    public Result<?> ipLogs(List<String> ips) {
        return haiLogService.listByIps(ips);
    }


    /**
     * 获取当前ip的输入信息及操作日志
     *
     * @param fish
     * @return
     */
    @PostMapping("/fInfo")
    public Result<?> fishInfo(Fish fish) {
        Fish fishInfo = fishService.getFishInfo(fish);
        List<HaiLog> haiLogs = new ArrayList<>();
        if (ObjectUtils.isNotEmpty(fishInfo)) {
            haiLogs = haiLogService.selectHaiLogList(new LambdaQueryWrapper<HaiLog>() {{
                eq(HaiLog::getOperIp, fishInfo.getIp());
            }});
        }
        List<HaiLog> finalHaiLogs = haiLogs;
        JSONObject jsonObject = new JSONObject() {{
            put("fish", fishInfo);
            put("fishLog", finalHaiLogs);
        }};
        return Result.ok(jsonObject);
    }
}
