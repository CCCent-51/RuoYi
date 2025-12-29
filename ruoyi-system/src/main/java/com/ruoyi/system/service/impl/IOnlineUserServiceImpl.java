package com.ruoyi.system.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.RedisConstants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.system.domain.SysUserOnline;
import com.ruoyi.system.service.IOnlineUserService;
import com.ruoyi.system.service.ISysUserOnlineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class IOnlineUserServiceImpl implements IOnlineUserService {

    @Autowired
    private ISysUserOnlineService userOnlineService;

    @Autowired
    private RedisCache redisCache;

    @Override
    public Map<String, Object> getOnlineStats() {
        Map<String, Object> map = new HashMap<>();
        // 后台在线人员
        map.put("backendOnline",getOnlineCount());
        // 前台在线人员
        Set<Object> activeSessions = redisCache.getCacheSet(RedisConstants.ACTIVE_SESSIONS_KEY);
        map.put("frontOnline", activeSessions.size());
        return map;
    }

    private Integer getOnlineCount() {
        Collection<String> keys = redisCache.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        List<SysUserOnline> userOnlineList = new ArrayList<SysUserOnline>();
        for (String key : keys) {
            Object cacheObject = redisCache.getCacheObject(key);
            LoginUser user = JSONObject.parseObject(JSONObject.toJSONString(cacheObject), LoginUser.class);
            userOnlineList.add(userOnlineService.loginUserToUserOnline(user));
        }
        Collections.reverse(userOnlineList);
        userOnlineList.removeAll(Collections.singleton(null));
        return userOnlineList.size();
    }
}
