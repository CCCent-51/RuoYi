package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.system.mapper.TrackerMapper;
import com.ruoyi.system.service.ITrackerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TrackerServiceImpl implements ITrackerService {

    @Autowired
    private TrackerMapper trackerMapper;

    @Async("threadPoolTaskExecutor") // 异步执行
    @Override
    public void asyncPersistToDb(JSONObject currentState, JSONObject submitSnap, String pageName) {
        log.info("currentState: {},submitSnap: {},pageName: {}",currentState,submitSnap,pageName);
    }
}
