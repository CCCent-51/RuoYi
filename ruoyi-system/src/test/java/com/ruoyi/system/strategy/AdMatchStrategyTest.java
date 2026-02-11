package com.ruoyi.system.strategy;

import com.ruoyi.common.enums.AdMatchStrategyFieldNameEnum;
import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.system.cache.AdStrategyCache;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 任务三：匹配引擎单元测试
 * 显式初始化以排除环境导致的 NPE
 */
public class AdMatchStrategyTest
{
    @Test
    public void testMatchSuccess_WithMultipleConditions()
    {
        AdMatchEngine engine = new AdMatchEngine(java.util.Arrays.asList(new InMatchTypeHandler()));
        List<AdStrategyCache.AdStrategyCacheModel> strategies = new ArrayList<>();
        strategies.add(createStrategy(1L, 1001L, 1,
            createCondition(AdMatchStrategyFieldNameEnum.CHANNEL_ID, AdMatchStrategyMatchTypeEnum.IN, setOf("100", "200")),
            createCondition(AdMatchStrategyFieldNameEnum.LINK_ID, AdMatchStrategyMatchTypeEnum.IN, setOf("L1"))
        ));

        MatchContext ctxA = new MatchContext();
        ctxA.addParam(AdMatchStrategyFieldNameEnum.CHANNEL_ID, "100");
        ctxA.addParam(AdMatchStrategyFieldNameEnum.LINK_ID, "L1");
        
        Long result = engine.matchConfigId(ctxA, strategies);
        assertEquals(Long.valueOf(1001L), result);

        MatchContext ctxB = new MatchContext();
        ctxB.addParam(AdMatchStrategyFieldNameEnum.CHANNEL_ID, "999");
        assertEquals(Long.valueOf(1001L), engine.matchConfigId(ctxB, strategies));
    }

    @Test
    public void testWildcardMatch_WhenConditionValueIsEmpty()
    {
        AdMatchEngine engine = new AdMatchEngine(java.util.Arrays.asList(new InMatchTypeHandler()));
        List<AdStrategyCache.AdStrategyCacheModel> strategies = new ArrayList<>();
        strategies.add(createStrategy(1L, 1001L, 1,
            createCondition(AdMatchStrategyFieldNameEnum.CHANNEL_ID, AdMatchStrategyMatchTypeEnum.IN, Collections.emptySet())
        ));

        MatchContext ctx = new MatchContext();
        ctx.addParam(AdMatchStrategyFieldNameEnum.CHANNEL_ID, "any_value");
        assertEquals(Long.valueOf(1001L), engine.matchConfigId(ctx, strategies));
    }

    @Test
    public void testFallbackToLastStrategy()
    {
        AdMatchEngine engine = new AdMatchEngine(java.util.Arrays.asList(new InMatchTypeHandler()));
        List<AdStrategyCache.AdStrategyCacheModel> strategies = new ArrayList<>();
        strategies.add(createStrategy(1L, 1001L, 1,
            createCondition(AdMatchStrategyFieldNameEnum.CHANNEL_ID, AdMatchStrategyMatchTypeEnum.IN, setOf("A"))
        ));
        strategies.add(createStrategy(2L, 1002L, 2,
            createCondition(AdMatchStrategyFieldNameEnum.CHANNEL_ID, AdMatchStrategyMatchTypeEnum.IN, setOf("B"))
        ));

        MatchContext ctx = new MatchContext();
        ctx.addParam(AdMatchStrategyFieldNameEnum.CHANNEL_ID, "C");
        assertEquals(Long.valueOf(1002L), engine.matchConfigId(ctx, strategies));
    }

    @Test
    public void testEmptyStrategiesReturnsNull()
    {
        AdMatchEngine engine = new AdMatchEngine(java.util.Arrays.asList(new InMatchTypeHandler()));
        assertNull(engine.matchConfigId(new MatchContext(), Collections.emptyList()));
    }

    private AdStrategyCache.AdStrategyCacheModel createStrategy(Long sid, Long cid, Integer seq, AdStrategyCache.ConditionItemCache... conds)
    {
        AdStrategyCache.AdStrategyCacheModel m = new AdStrategyCache.AdStrategyCacheModel();
        m.setStrategyId(sid);
        m.setConfigId(cid);
        m.setSequence(seq);
        m.setConditions(Arrays.asList(conds));
        return m;
    }

    private AdStrategyCache.ConditionItemCache createCondition(AdMatchStrategyFieldNameEnum f, AdMatchStrategyMatchTypeEnum t, Object val)
    {
        AdStrategyCache.ConditionItemCache c = new AdStrategyCache.ConditionItemCache();
        c.setFieldName(f);
        c.setMatchType(t);
        c.setParsedValue(val);
        return c;
    }

    private Set<String> setOf(String... args)
    {
        return new HashSet<>(Arrays.asList(args));
    }
}
