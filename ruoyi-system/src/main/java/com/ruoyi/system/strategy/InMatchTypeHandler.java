package com.ruoyi.system.strategy;

import java.util.Collections;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.cache.AdStrategyCache;

/**
 * in 匹配符处理器
 */
import org.springframework.stereotype.Component;

@Component
public class InMatchTypeHandler implements MatchTypeHandler
{
    private static final Logger log = LoggerFactory.getLogger(InMatchTypeHandler.class);

    @Override
    public AdMatchStrategyMatchTypeEnum getMatchType()
    {
        return AdMatchStrategyMatchTypeEnum.IN;
    }

    @Override
    public boolean isMatch(String paramValue, AdStrategyCache.ConditionItemCache condition)
    {
        if (condition == null)
        {
            return false;
        }

        if (condition.getMatchType() == null)
        {
            log.error("InMatchTypeHandler.isMatch# 数据异常：匹配类型为空 fieldName={}",
                condition.getFieldName() != null ? condition.getFieldName().getCode() : "unknown");
            return false;
        }

        if (condition.getMatchType() != AdMatchStrategyMatchTypeEnum.IN)
        {
            log.error("InMatchTypeHandler.isMatch# 逻辑异常：收到非IN类型的条件 expected=IN, actual={}, fieldName={}",
                condition.getMatchType().getCode(),
                condition.getFieldName() != null ? condition.getFieldName().getCode() : "unknown");
            return false;
        }

        Object parsed = condition.getParsedValue();
        Set<String> set;
        try
        {
            @SuppressWarnings("unchecked")
            Set<String> tmp = (Set<String>) parsed;
            set = tmp;
        }
        catch (Exception e)
        {
            log.error("InMatchTypeHandler.isMatch# 条件值类型不正确 parsedValueClass={} msg={}", parsed != null ? parsed.getClass().getName() : null, e.getMessage());
            set = Collections.emptySet();
        }

        // 条件值为空：认为命中（通配）
        if (set == null || set.isEmpty())
        {
            return true;
        }

        // 参数为空但条件非空：不命中
        if (StringUtils.isEmpty(paramValue))
        {
            return false;
        }

        String trimmed = paramValue.trim();
        if (StringUtils.isEmpty(trimmed))
        {
            return false;
        }

        return set.contains(trimmed);
    }
}

