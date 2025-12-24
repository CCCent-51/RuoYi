package com.ruoyi.system.service;

import com.alibaba.fastjson2.JSONObject;

public interface ITrackerService {
    void asyncPersistToDb(JSONObject currentState, JSONObject submitSnap, String pageName);
}
