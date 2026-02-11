package com.ruoyi.system.cache;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.ruoyi.common.enums.AdMatchStrategyFieldNameEnum;
import com.ruoyi.common.enums.AdMatchStrategyMatchTypeEnum;
import com.ruoyi.common.utils.StringUtils;

import static com.ruoyi.common.constant.AdMatchStrategyConstants.MatchConditionJsonKeys;
import com.ruoyi.system.domain.AdMatchStrategyConfig;
import com.ruoyi.system.mapper.AdMatchStrategyConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 广告位匹配策略本地缓存
 */
@Component
public class AdStrategyCache
{
    private static final Logger log = LoggerFactory.getLogger(AdStrategyCache.class);

    public static class AdStrategyCacheModel
    {
        private Long strategyId;
        private Long configId;
        private Integer sequence;
        private List<ConditionItemCache> conditions;

        public Long getStrategyId()
        {
            return strategyId;
        }

        public void setStrategyId(Long strategyId)
        {
            this.strategyId = strategyId;
        }

        public Long getConfigId()
        {
            return configId;
        }

        public void setConfigId(Long configId)
        {
            this.configId = configId;
        }

        public Integer getSequence()
        {
            return sequence;
        }

        public void setSequence(Integer sequence)
        {
            this.sequence = sequence;
        }

        public List<ConditionItemCache> getConditions()
        {
            return conditions;
        }

        public void setConditions(List<ConditionItemCache> conditions)
        {
            this.conditions = conditions != null ? conditions : Collections.emptyList();
        }
    }

    public static class ConditionItemCache
    {
        private AdMatchStrategyFieldNameEnum fieldName;
        private AdMatchStrategyMatchTypeEnum matchType;
        private Object parsedValue;

        public AdMatchStrategyFieldNameEnum getFieldName()
        {
            return fieldName;
        }

        public void setFieldName(AdMatchStrategyFieldNameEnum fieldName)
        {
            this.fieldName = fieldName;
        }

        public AdMatchStrategyMatchTypeEnum getMatchType()
        {
            return matchType;
        }

        public void setMatchType(AdMatchStrategyMatchTypeEnum matchType)
        {
            this.matchType = matchType;
        }

        public Object getParsedValue()
        {
            return parsedValue;
        }

        public void setParsedValue(Object parsedValue)
        {
            this.parsedValue = parsedValue;
        }
    }

    private final LoadingCache<Long, List<AdStrategyCacheModel>> strategyCache;

    @Autowired
    private AdMatchStrategyConfigMapper adMatchStrategyConfigMapper;

    public AdStrategyCache()
    {
        this.strategyCache = Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(5))
            .refreshAfterWrite(Duration.ofMinutes(4))
            .build(this::loadByAppId);
    }

    public List<AdStrategyCacheModel> getListByAppIdFromLCache(Long appId)
    {
        if (appId == null)
        {
            return Collections.emptyList();
        }
        try
        {
            List<AdStrategyCacheModel> list = strategyCache.get(appId);
            return list != null ? list : Collections.emptyList();
        }
        catch (Exception e)
        {
            log.error("AdStrategyCache.getListByAppIdFromLCache# 异常 appId={} msg={}", appId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private List<AdStrategyCacheModel> loadByAppId(Long appId)
    {
        try
        {
            final int pageSize = 30;
            int offset = 0;

            List<AdStrategyCacheModel> res = new ArrayList<>();
            while (true)
            {
                List<AdMatchStrategyConfig> page = adMatchStrategyConfigMapper.selectValidByAppIdOrderBySequencePage(appId, offset, pageSize);
                if (page == null || page.isEmpty())
                {
                    break;
                }

                for (AdMatchStrategyConfig c : page)
                {
                    if (c == null)
                    {
                        continue;
                    }
                    AdStrategyCacheModel m = convert(c);
                    if (m != null)
                    {
                        res.add(m);
                    }
                }

                if (page.size() < pageSize)
                {
                    break;
                }
                offset += pageSize;
            }

            return res;
        }
        catch (Exception e)
        {
            log.error("AdStrategyCache.loadByAppId# 加载策略失败 appId={} msg={}", appId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private AdStrategyCacheModel convert(AdMatchStrategyConfig config)
    {
        AdStrategyCacheModel model = new AdStrategyCacheModel();
        model.setStrategyId(config.getStrategyId());
        model.setConfigId(config.getConfigId());
        model.setSequence(config.getSequence());

        List<ConditionItemCache> conditions = new ArrayList<>();
        String matchConditionStr = config.getMatchCondition();
        if (StringUtils.isNotEmpty(matchConditionStr))
        {
            try
            {
                JSONArray array = JSON.parseArray(matchConditionStr);
                for (int i = 0; i < array.size(); i++)
                {
                    JSONObject obj = array.getJSONObject(i);
                    if (obj == null)
                    {
                        continue;
                    }

                    String fieldNameCode = obj.getString(MatchConditionJsonKeys.FIELD_NAME);
                    String matchTypeCode = obj.getString(MatchConditionJsonKeys.MATCH_TYPE);
                    String matchValue = obj.getString(MatchConditionJsonKeys.MATCH_VALUE);

                    AdMatchStrategyFieldNameEnum fieldName = getFieldNameEnum(fieldNameCode);
                    AdMatchStrategyMatchTypeEnum matchType = getMatchTypeEnum(matchTypeCode);

                    if (fieldName == null || matchType == null)
                    {
                        continue;
                    }

                    ConditionItemCache item = new ConditionItemCache();
                    item.setFieldName(fieldName);
                    item.setMatchType(matchType);
                    item.setParsedValue(parseValue(matchType, matchValue));
                    conditions.add(item);
                }
            }
            catch (Exception e)
            {
                log.error("AdStrategyCache.convert# 解析匹配条件失败 strategyId={} msg={}", config.getStrategyId(), e.getMessage(), e);
            }
        }
        model.setConditions(conditions);
        return model;
    }

    private AdMatchStrategyFieldNameEnum getFieldNameEnum(String code)
    {
        if (StringUtils.isEmpty(code))
        {
            return null;
        }
        for (AdMatchStrategyFieldNameEnum e : AdMatchStrategyFieldNameEnum.values())
        {
            if (e.getCode().equals(code))
            {
                return e;
            }
        }
        return null;
    }

    private AdMatchStrategyMatchTypeEnum getMatchTypeEnum(String code)
    {
        if (StringUtils.isEmpty(code))
        {
            return null;
        }
        for (AdMatchStrategyMatchTypeEnum e : AdMatchStrategyMatchTypeEnum.values())
        {
            if (e.getCode().equals(code))
            {
                return e;
            }
        }
        return null;
    }

    private Object parseValue(AdMatchStrategyMatchTypeEnum type, String value)
    {
        if (type == AdMatchStrategyMatchTypeEnum.IN)
        {
            if (StringUtils.isEmpty(value))
            {
                return Collections.emptySet();
            }
            String[] parts = value.split(",");
            Set<String> set = new HashSet<>();
            for (String p : parts)
            {
                if (StringUtils.isEmpty(p))
                {
                    continue;
                }
                String trimmed = p.trim();
                if (StringUtils.isNotEmpty(trimmed))
                {
                    set.add(trimmed);
                }
            }
            return set;
        }
        return value;
    }
}
