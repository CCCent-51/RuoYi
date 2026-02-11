package com.ruoyi.system.strategy;

import com.ruoyi.common.enums.AdMatchStrategyFieldNameEnum;
import com.ruoyi.system.domain.dto.DeliveryParamsInfo;
import java.util.HashMap;
import java.util.Map;

/**
 * 匹配参数上下文，用于解耦业务参数与匹配引擎
 */
public class MatchContext {
    private final Map<AdMatchStrategyFieldNameEnum, String> params = new HashMap<>();

    public void addParam(AdMatchStrategyFieldNameEnum field, String value) {
        params.put(field, value);
    }

    public String getParam(AdMatchStrategyFieldNameEnum field) {
        return params.get(field);
    }

    /**
     * 从投放参数构建通用上下文
     */
    public static MatchContext fromDeliveryParams(DeliveryParamsInfo info) {
        MatchContext context = new MatchContext();
        if (info != null) {
            context.addParam(AdMatchStrategyFieldNameEnum.CHANNEL_ID, info.getUaChannelId());
            context.addParam(AdMatchStrategyFieldNameEnum.LINK_ID, info.getUaLinkId());
        }
        return context;
    }
}

