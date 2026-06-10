package com.ruoyi.framework.interceptor.impl;

import java.util.concurrent.TimeUnit;

import com.ruoyi.common.utils.sign.Md5Utils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.filter.RepeatedlyRequestWrapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpHelper;
import com.ruoyi.framework.interceptor.RepeatSubmitInterceptor;

/**
 * 判断请求url和数据是否和上一次相同，
 * 如果和上次相同，则是重复提交表单。 有效时间为10秒内。
 * 
 * @author ruoyi
 */
@Component
public class SameUrlDataInterceptor extends RepeatSubmitInterceptor
{
    // 令牌自定义标识
    @Value("${token.header}")
    private String header;
    @Autowired
    private RedisCache redisCache;

    @Override
    public boolean isRepeatSubmit(HttpServletRequest request, RepeatSubmit annotation)
    {
        String nowParams = "";
        if (request instanceof RepeatedlyRequestWrapper repeatedlyRequest)
        {
            nowParams = HttpHelper.getBodyString(repeatedlyRequest);
        }

        // body参数为空，获取Parameter的数据
        if (StringUtils.isEmpty(nowParams))
        {
            nowParams = JSON.toJSONString(request.getParameterMap());
        }

        // 请求地址（作为存放cache的key值）
        String url = request.getRequestURI();

        // 请求token
        String token = StringUtils.trimToEmpty(request.getHeader(header));

        // token + 请求参数组成唯一标识
        String submitKey = Md5Utils.hash(token + nowParams);

        // redis唯一key（指定key + url + MD5(token + 参数)）
        String cacheRepeatKey = CacheConstants.REPEAT_SUBMIT_KEY + url + ":" + submitKey;

        Boolean result = redisCache.setObjectIfAbsent(cacheRepeatKey, "", annotation.interval(), TimeUnit.MILLISECONDS);

        // 如果设置成功，说明是第一次请求，不是重复提交
        return !Boolean.TRUE.equals(result);
    }

}
