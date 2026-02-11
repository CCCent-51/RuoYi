package com.ruoyi.system.strategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.system.cache.AdStrategyCache;

/**
 * 广告匹配策略引擎
 */
@Component
public class AdMatchEngine
{
    private static final Logger log = LoggerFactory.getLogger(AdMatchEngine.class);

    private final Map<AdMatchStrategyMatchTypeEnum, MatchTypeHandler> handlerMap = new HashMap<>();

    @Autowired
    public AdMatchEngine(List<MatchTypeHandler> handlers)
    {
        if (handlers != null)
        {
            for (MatchTypeHandler handler : handlers)
            {
                handlerMap.put(handler.getMatchType(), handler);
            }
        }
    }

    /**
     * 命中目标配置ID
     *
     * @param context    通用上下文
     * @param strategies 策略列表（按 sequence 升序）
     * @return configId，未命中且无策略则返回 null
     */
    public Long matchConfigId(MatchContext context, List<AdStrategyCache.AdStrategyCacheModel> strategies)
    {
        if (strategies == null || strategies.isEmpty())
        {
            return null;
        }

        for (AdStrategyCache.AdStrategyCacheModel strategy : strategies)
        {
            if (strategy == null)
            {
                continue;
            }
            if (isStrategyMatch(context, strategy))
            {
                log.debug("======命中策略id:{},配置id:{}", strategy.getStrategyId(), strategy.getConfigId());
                return strategy.getConfigId();
            }
        }

        // 全部不命中：兜底最后一个
        AdStrategyCache.AdStrategyCacheModel last = strategies.get(strategies.size() - 1);
        log.debug("======全部不命中,兜底最后一个策略id:{},配置id:{}", last.getStrategyId(), last.getConfigId());
        return last != null ? last.getConfigId() : null;
    }

    private boolean isStrategyMatch(MatchContext context, AdStrategyCache.AdStrategyCacheModel strategy)
    {
        List<AdStrategyCache.ConditionItemCache> conditions = strategy.getConditions();
        if (conditions == null || conditions.isEmpty())
        {
            // 未配置任何条件：视为命中
            return true;
        }

        for (AdStrategyCache.ConditionItemCache condition : conditions)
        {
            if (condition == null || condition.getFieldName() == null || condition.getMatchType() == null)
            {
                continue;
            }

            // 条件值为空：认为命中（通配）
            Object parsedValue = condition.getParsedValue();
            if (parsedValue == null)
            {
                continue;
            }

            String paramValue = context != null ? context.getParam(condition.getFieldName()) : null;
            MatchTypeHandler handler = handlerMap.get(condition.getMatchType());
            if (handler == null)
            {
                log.error("AdMatchEngine.isStrategyMatch# 未找到匹配符处理器 matchType={}", condition.getMatchType().getCode());
                return false;
            }

            // 增加一致性校验：确保处理器支持的类型与当前条件类型一致
            if (handler.getMatchType() != condition.getMatchType())
            {
                log.error("AdMatchEngine.isStrategyMatch# 路由异常：处理器类型不匹配 expected={}, actual={}, fieldName={}",
                    condition.getMatchType().getCode(), handler.getMatchType().getCode(), condition.getFieldName().getCode());
                return false;
            }

            boolean matched;
            try
            {
                matched = handler.isMatch(paramValue, condition);
            }
            catch (Exception e)
            {
                log.error("AdMatchEngine.isStrategyMatch# 匹配异常 matchType={} fieldName={} msg={}",
                    condition.getMatchType().getCode(), condition.getFieldName().getCode(), e.getMessage(), e);
                return false;
            }

            if (!matched)
            {
                return false;
            }
        }

        return true;
    }
}

