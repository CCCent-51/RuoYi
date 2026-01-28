package com.ruoyi.system.util;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ruoyi.system.domain.dto.DeliveryParamsInfo;

/**
 * originalDeliveryParams 解析工具
 */
public final class DeliveryParamsParseUtils
{
    private static final Logger log = LoggerFactory.getLogger(DeliveryParamsParseUtils.class);

    private DeliveryParamsParseUtils()
    {
    }

    /**
     * 解析 originalDeliveryParams 字符串，未 URL 解码，遇到异常返回字段均为 null 的对象
     */
    public static DeliveryParamsInfo parse(String params)
    {
        DeliveryParamsInfo info = new DeliveryParamsInfo();
        if (StringUtils.isBlank(params))
        {
            return info;
        }

        Map<String, String> kvMap = new HashMap<>();
        try
        {
            String[] pairs = params.split("&");
            for (String pair : pairs)
            {
                if (StringUtils.isBlank(pair))
                {
                    continue;
                }
                int idx = pair.indexOf('=');
                if (idx <= 0)
                {
                    continue;
                }
                String key = pair.substring(0, idx).trim();
                if (kvMap.containsKey(key))
                {
                    // 单个 key 多次出现时取第一个
                    continue;
                }
                String value = idx == pair.length() - 1 ? "" : pair.substring(idx + 1);
                kvMap.put(key, trimToNull(value));
            }
        }
        catch (Exception ex)
        {
            log.error("DeliveryParamsParseUtils.parse# 解析异常 raw={} msg={}", abbreviate(params), ex.getMessage());
            return info;
        }

        info.setOaid(kvMap.get("oaid"));
        info.setUserIp(kvMap.get("ip"));
        info.setRequestId(kvMap.get("request_id"));
        info.setUaChannelId(kvMap.get("channel_id"));
        info.setUaLinkId(kvMap.get("link_id"));
        // 当前无对应参数，置为 null
        info.setUaLandingId(null);
        info.setUaSiteId(null);
        info.setUaAccountId(null);
        info.setUaPlanId(kvMap.get("campaign_id"));
        info.setUaGroupId(kvMap.get("group_id"));
        info.setUaCreativeId(kvMap.get("creative_id"));
        info.setUaTrackId(kvMap.get("track_id"));
        info.setUaAdvertiserId(kvMap.get("advertiser_id"));

        return info;
    }

    private static String trimToNull(String s)
    {
        if (s == null)
        {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String abbreviate(String s)
    {
        if (s == null)
        {
            return null;
        }
        return s.length() > 500 ? s.substring(0, 500) + "..." : s;
    }
}

