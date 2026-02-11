package com.ruoyi.system.strategy;

import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.system.cache.AdStrategyCache;

/**
 * 匹配符处理器
 */
public interface MatchTypeHandler
{
    /**
     * 获取支持的匹配类型
     */
    AdMatchStrategyMatchTypeEnum getMatchType();

    /**
     * 是否命中
     *
     * @param paramValue 请求参数值（可能为空）
     * @param condition  条件
     * @return 是否命中
     */
    boolean isMatch(String paramValue, AdStrategyCache.ConditionItemCache condition);
}

